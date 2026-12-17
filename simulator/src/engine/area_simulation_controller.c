#define _POSIX_C_SOURCE 200809L
#include <stdio.h>
#include <stdlib.h>
#include <signal.h>
#include <string.h>
#include <sys/wait.h>
#include <sys/mman.h>
#include <fcntl.h>
#include <math.h>
#include <errno.h>

#include "engine/area_simulation_controller.h"
#include "utils/helpers.h"
#include "utils/constants.h"
#include "engine/simulation.h"
#include "engine/report_generator.h"
#include "engine/flight_report.h"
#include "utils/math.h"
#include <pthread.h>
#include <unistd.h>

#define ERROR_MSG_THRESHOLD_EXCEEDED "[CRITICAL!] Simulation safety limit exceeded! Aborting simulation... \n"

int append_snapshot(flight_report_t *report, const simulation_snapshot_t *snapshot) {
    simulation_snapshot_t *resized;

    if (!report || !snapshot) return FAIL_CODE;

    resized = (simulation_snapshot_t*)realloc(report->snapshots, (report->count + 1) * sizeof(simulation_snapshot_t));
    if (!resized) return FAIL_CODE;

    report->snapshots = resized;
    report->snapshots[report->count] = *snapshot;
    report->count++;
    return SUCCESS_CODE;
}

void collect_wait_status(area_simulation_t *area_sim, size_t idx, int wait_flags) {
    int status;
    pid_t wpid;
    flight_runtime_t *runtime;

    if (!area_sim) return;

    runtime = &area_sim->flights_runtime[idx];
    if (runtime->pid <= 0) return;

    do {
        wpid = waitpid(runtime->pid, &status, wait_flags);
    } while (wpid < 0 && errno == EINTR);

    if (wpid < 0) {
        if (errno == ECHILD) {
            runtime->pid = 0;
            runtime->status.exited_normally = 1; // Assume exited to drain/clean up
        }
        return;
    }
    if (wpid == 0) {
        // Child is still running
        return;
    }

    runtime->pid = 0;
    if (WIFEXITED(status)) {
        runtime->status.exited_normally = 1;
        runtime->status.exit_code = WEXITSTATUS(status);
    } else if (WIFSIGNALED(status)) {
        runtime->status.terminated_by_signal = 1;
        runtime->status.signal_number = WTERMSIG(status);
    }
}

int collect_snapshots_for_step(area_simulation_t *area_sim, int *active_flights) {
    size_t n_simulations = area_sim->n_simulations;
    
    for (size_t i = 0; i < n_simulations; i++) {
        flight_runtime_t *runtime = &area_sim->flights_runtime[i];

        if (runtime->status.landed || runtime->status.terminated_by_signal) {
            continue;
        }

        // 1. Check process exit status (WNOHANG) first
        if (runtime->pid > 0) {
            collect_wait_status(area_sim, i, WNOHANG);
        }

        // 2. If child exited normally, drain the final snapshot via sem_trywait
        if (runtime->pid == 0 && runtime->status.exited_normally) {
            if (sem_trywait(runtime->sem_flight.sem) == 0) {
                (*active_flights)++;
                simulation_snapshot_t snapshot = *(runtime->flight_snapshot);
                if (append_snapshot(&runtime->report, &snapshot) != SUCCESS_CODE) {
                    perror("Failed to append flight snapshot");
                    return FAIL_CODE;
                }
            }
            runtime->status.landed = 1;
            continue;
        }

        // 3. If abnormally terminated (crashed), skip it
        if (runtime->pid == 0 && runtime->status.terminated_by_signal) {
            continue;
        }

        // 4. Otherwise it's still running, block waiting on sem_flight
        if (sem_wait(runtime->sem_flight.sem) == -1) {
            perror("Error waiting on flight semaphore");
            return FAIL_CODE;
        }

        (*active_flights)++;
        simulation_snapshot_t snapshot = *(runtime->flight_snapshot);
        if (append_snapshot(&runtime->report, &snapshot) != SUCCESS_CODE) {
            perror("Failed to append flight snapshot");
            return FAIL_CODE;
        }

        if (snapshot.landed) {
            runtime->status.landed = 1;
        }
    }

    return SUCCESS_CODE;
}

void terminate_all_flights(const area_simulation_t *area_sim) {
    size_t n_simulations = area_sim->n_simulations;
    
    for (size_t i = 0; i < n_simulations; i++) {
        const flight_runtime_t* runtime = &area_sim->flights_runtime[i];
        if (runtime->pid > 0) {
            (void)kill(runtime->pid, SIGTERM);

            if (runtime->sem_controller.sem != SEM_FAILED) {
                (void)sem_post(runtime->sem_controller.sem);
            }
        }
    }
}

void advance_running_flights(const area_simulation_t *area_sim) {
    for (size_t i = 0; i < area_sim->n_simulations; i++) {
        const flight_runtime_t *runtime = &area_sim->flights_runtime[i];
        if (runtime->pid > 0 && !runtime->status.landed && 
            !runtime->status.exited_normally && !runtime->status.terminated_by_signal) {
            sem_post(runtime->sem_controller.sem);
        }
    }
}

void collect_remaining_exit_statuses(area_simulation_t *area_sim) {
    
    for (size_t i = 0; i < area_sim->n_simulations; i++) {
        flight_runtime_t *runtime = &area_sim->flights_runtime[i];
        
        if (runtime->status.exited_normally || runtime->status.terminated_by_signal) continue;
        collect_wait_status(area_sim, i, 0);
    }
}

int finalize_simulation(area_simulation_t *area_sim, const char *report_path) {
    int report_result;

    collect_remaining_exit_statuses(area_sim);
    report_result = finalize_parent_threads(area_sim, report_path);
    cleanup_area_simulation(area_sim);
    return report_result;
}

int init_area_simulation(area_simulation_t* area_sim, const configuration_t* config, size_t n_flights) {
    if (!area_sim || !config) {
        return FAIL_CODE;
    }

    memset(area_sim, 0, sizeof(*area_sim));
    area_sim->config = *config;
    area_sim->current_time = config->timing.start_time;
    area_sim->n_simulations = n_flights;
    area_sim->flights_runtime = (flight_runtime_t*)calloc(n_flights, sizeof(flight_runtime_t));

    if (n_flights > 0 && !area_sim->flights_runtime) {
        perror("Failed to allocate memory during simulation init.");
        return FAIL_CODE;
    }

    if (n_flights > 0) {
        area_sim->shm_manager.size = n_flights * sizeof(simulation_snapshot_t); //Create region with size of all simulations
        strncpy(area_sim->shm_manager.name, SHM_REGION, sizeof(area_sim->shm_manager.name) - 1);
        
        // Unlink first to prevent stale size/permission issues
        shm_unlink(SHM_REGION);
        
        area_sim->shm_manager.fd = shm_open(SHM_REGION, O_CREAT | O_RDWR, 0666); //Open region
        if (area_sim->shm_manager.fd == -1) {
            fprintf(stderr, "[INIT] shm_open failed: %s\n", strerror(errno));
            return FAIL_CODE;
        }

        if (ftruncate(area_sim->shm_manager.fd, area_sim->shm_manager.size) == -1) {
            fprintf(stderr, "[INIT] ftruncate failed: %s\n", strerror(errno));
            close(area_sim->shm_manager.fd);
            return FAIL_CODE;
        }

        area_sim->shm_manager.ptr = mmap(0, area_sim->shm_manager.size, PROT_READ | PROT_WRITE, MAP_SHARED, area_sim->shm_manager.fd, 0); //Map region to memory
        if (area_sim->shm_manager.ptr == MAP_FAILED){
            fprintf(stderr, "[INIT] mmap failed: %s\n", strerror(errno));
            close(area_sim->shm_manager.fd);
            return FAIL_CODE;
        }

        simulation_snapshot_t *shared_snapshots = (simulation_snapshot_t *)area_sim->shm_manager.ptr;
        // Map each flight's snapshot to its corresponding shared memory region
        for (size_t i = 0; i < n_flights; i++) {
            area_sim->flights_runtime[i].flight_snapshot = &shared_snapshots[i];

            snprintf(area_sim->flights_runtime[i].sem_flight.name, sizeof(area_sim->flights_runtime[i].sem_flight.name), "/sem_flight_%zu", i);
            snprintf(area_sim->flights_runtime[i].sem_controller.name, sizeof(area_sim->flights_runtime[i].sem_controller.name), "/sem_controller_%zu", i);

            // Clean up any stale named semaphores from previous runs to ensure value 0
            sem_unlink(area_sim->flights_runtime[i].sem_flight.name);
            sem_unlink(area_sim->flights_runtime[i].sem_controller.name);

            // O_CREAT flag creates the semaphore if it doesn't exist. Initial value is 0.
            area_sim->flights_runtime[i].sem_flight.sem = sem_open(area_sim->flights_runtime[i].sem_flight.name, O_CREAT, 0666, 0);
            area_sim->flights_runtime[i].sem_controller.sem = sem_open(area_sim->flights_runtime[i].sem_controller.name, O_CREAT, 0666, 0);

            if (area_sim->flights_runtime[i].sem_flight.sem == SEM_FAILED || 
                area_sim->flights_runtime[i].sem_controller.sem == SEM_FAILED) {
                perror("Failed to create named semaphores");
                return FAIL_CODE;
            }
        }
    }

    return SUCCESS_CODE;
}

void cleanup_area_simulation(area_simulation_t* area_sim) {
    if (!area_sim) return;

    destroy_parent_thread_state(area_sim);

    if (area_sim->flights_runtime) {
        terminate_all_flights(area_sim);

        for (size_t i = 0; i < area_sim->n_simulations; i++) {
            if (area_sim->flights_runtime[i].pid > 0) {
                waitpid(area_sim->flights_runtime[i].pid, NULL, 0);
            }
            free(area_sim->flights_runtime[i].report.snapshots);

            // Cleanup Semaphores
            if (area_sim->flights_runtime[i].sem_flight.sem != SEM_FAILED) {
                sem_close(area_sim->flights_runtime[i].sem_flight.sem);
            }
            if (area_sim->flights_runtime[i].sem_controller.sem != SEM_FAILED) {
                sem_close(area_sim->flights_runtime[i].sem_controller.sem);
            }
            sem_unlink(area_sim->flights_runtime[i].sem_flight.name);
            sem_unlink(area_sim->flights_runtime[i].sem_controller.name);
        }
        free(area_sim->flights_runtime);
    }

    if (area_sim->shm_manager.ptr && area_sim->shm_manager.ptr != MAP_FAILED) {
        munmap(area_sim->shm_manager.ptr, area_sim->shm_manager.size); //Unmap region from memory
        close(area_sim->shm_manager.fd); //Close file descriptor
        shm_unlink(area_sim->shm_manager.name); //Unlink region
    }
}

int create_simulations(area_simulation_t* area_sim, flight_t* flights) {
    size_t n_simulations = area_sim->n_simulations;

    for (size_t i = 0; i < n_simulations; i++) {
        fflush(stdout);
        fflush(stderr);
        pid_t pid = fork();

        if (pid == -1) {
            perror("Failed to create new flight process.");
            return FAIL_CODE;
        }

        if (pid == 0) {
            // Close inherited semaphore references in the child context before re-opening them
            for (size_t j = 0; j < n_simulations; j++) {
                if (area_sim->flights_runtime[j].sem_flight.sem != SEM_FAILED) {
                    sem_close(area_sim->flights_runtime[j].sem_flight.sem);
                }
                if (area_sim->flights_runtime[j].sem_controller.sem != SEM_FAILED) {
                    sem_close(area_sim->flights_runtime[j].sem_controller.sem);
                }
            }

            struct sigaction act;
            struct sigaction sa_term;
            memset(&act, 0, sizeof(struct sigaction));
            memset(&sa_term, 0, sizeof(struct sigaction));
            create_signal_configuration(&act, &sa_term);

            simulation_t sim;
            memset(&sim, 0, sizeof(simulation_t));
            // Pass the specific pointer to the shared memory array for this flight's snapshot
            // and the specific Named Semaphores names for this flight
            if (create_simulation(&sim, flights[i], area_sim->config.timing.start_time,
                               area_sim->config.timing.time_step_seconds, 
                               area_sim->flights_runtime[i].flight_snapshot,
                               area_sim->flights_runtime[i].sem_flight.name,
                               area_sim->flights_runtime[i].sem_controller.name) != SUCCESS_CODE) {
                exit(EXIT_FAILURE);
            }

            run_simulation(&sim);
        } else {
            strncpy(area_sim->flights_runtime[i].designator, flights[i].designator, FLIGHT_DESIGNATOR_MAX_LENGTH - 1);
            area_sim->flights_runtime[i].pid = pid;
        }
    }

    free(flights);
    return SUCCESS_CODE;
}

void terminate_early_and_reap(area_simulation_t* area_sim) {

    if (!area_sim) return;

    for (size_t i = 0; i < area_sim->n_simulations; i++) {
        collect_wait_status(area_sim, i, 0);
    }
}


int run_area_simulation(const configuration_t *config, flight_t *flights, size_t n_flights, const char *report_path) {
    area_simulation_t area_sim;
    const char *final_report_path = report_path ? report_path : REPORT_FILENAME;

    signal(SIGPIPE, SIG_IGN);

    memset(&area_sim,0,sizeof(area_simulation_t));
    if (init_area_simulation(&area_sim, config, n_flights) != SUCCESS_CODE) {
        return FAIL_CODE;
    }

    if (create_simulations(&area_sim, flights) != SUCCESS_CODE) {
        cleanup_area_simulation(&area_sim);
        return FAIL_CODE;
    }

    if (start_parent_threads(&area_sim) != SUCCESS_CODE) {
        cleanup_area_simulation(&area_sim);
        return FAIL_CODE;
    }

    while (area_sim.current_time <= config->timing.end_time) {
        int active_flights = 0;
        int safety_result;

        if (collect_snapshots_for_step(&area_sim, &active_flights) != SUCCESS_CODE) {
            cleanup_area_simulation(&area_sim);
            return FAIL_CODE;
        }

        if (active_flights == 0) {
            break;
        }

        safety_result = request_safety_scan(&area_sim);
        if (safety_result == SAFETY_SCAN_ERROR) {
            cleanup_area_simulation(&area_sim);
            return FAIL_CODE;
        }

        if (safety_result == SAFETY_SCAN_ABORT) {
            write(STDERR_FILENO, ERROR_MSG_THRESHOLD_EXCEEDED, sizeof(ERROR_MSG_THRESHOLD_EXCEEDED) - 1);
            area_sim.simulation_aborted = 1;
            terminate_all_flights(&area_sim);
            terminate_early_and_reap(&area_sim);
            break;
        }

        area_sim.current_time += config->timing.time_step_seconds;
        advance_running_flights(&area_sim);
    }

    return finalize_simulation(&area_sim, final_report_path);
}
