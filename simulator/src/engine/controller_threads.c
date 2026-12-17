#include "engine/area_simulation_controller.h"

#include <math.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "engine/report_generator.h"
#include "utils/constants.h"
#include "utils/math.h"

int safety_check(simulation_snapshot_t* snapshot1,
                 simulation_snapshot_t* snapshot2,
                 const safety_thresholds_t *thresholds) {
    position_t predicted_position_1;
    position_t predicted_position_2;

    if (!snapshot1 || !snapshot2 || !thresholds) {
        return 0;
    }

    if (calculate_horizontal_distance(snapshot1->current_position,
                                      snapshot2->current_position) <
            thresholds->horizontal_safe_distance &&
        fabs(snapshot1->current_position.alt -
             snapshot2->current_position.alt) <
            thresholds->vertical_safe_distance) {
        return 1;
    }

    for (int time = 0;
         time <= SIMULATION_PREDICTION_WINDOW_SECONDS;
         time += SIMULATION_PREDICTION_STEP_SECONDS) {
        calculate_predicted_position(
            &snapshot1->current_position,
            &snapshot1->current_speed,
            time,
            &predicted_position_1
        );
        calculate_predicted_position(
            &snapshot2->current_position,
            &snapshot2->current_speed,
            time,
            &predicted_position_2
        );

        if (calculate_horizontal_distance(predicted_position_1,
                                          predicted_position_2) <
                thresholds->horizontal_safe_distance &&
            fabs(predicted_position_1.alt - predicted_position_2.alt) <
                thresholds->vertical_safe_distance) {
            return 1;
        }
    }

    return 0;
}

static int flight_has_finished(const flight_runtime_t *runtime) {
    return runtime->status.landed ||
           runtime->status.terminated_by_signal ||
           runtime->status.exited_normally;
}

static void log_violation(const area_simulation_t *area_sim,
                          size_t flight_i,
                          size_t flight_j,
                          time_t timestamp) {
    char buffer[CONTROLLER_LOG_BUFFER_SIZE];
    int length = snprintf(
        buffer,
        sizeof(buffer),
        "[VIOLATION] Collision risk between %s and %s in instant %ld!\n",
        area_sim->flights_runtime[flight_i].designator,
        area_sim->flights_runtime[flight_j].designator,
        timestamp
    );

    if (length > 0) {
        size_t write_length = (size_t)length;
        if (write_length >= sizeof(buffer)) {
            write_length = sizeof(buffer) - 1;
        }
        (void)write(STDERR_FILENO, buffer, write_length);
    }
}

static int enqueue_violation(area_simulation_t *area_sim,
                             size_t flight_i,
                             size_t flight_j,
                             const simulation_snapshot_t *snapshot_i,
                             const simulation_snapshot_t *snapshot_j) {
    violation_manager_t *manager = &area_sim->violation_manager;
    violations_t event;
    size_t tail;
    size_t total_violations;

    event.timestamp = snapshot_i->current_time;
    event.flight_i = flight_i;
    event.flight_j = flight_j;
    event.snapshot_a = *snapshot_i;
    event.snapshot_b = *snapshot_j;

    pthread_mutex_lock(&manager->mutex);

    if (manager->pending_count >= manager->capacity) {
        pthread_mutex_unlock(&manager->mutex);
        return FAIL_CODE;
    }

    tail = (manager->pending_head + manager->pending_count) % manager->capacity;
    manager->pending_events[tail] = event;
    manager->pending_count++;
    manager->total_violations++;
    total_violations = manager->total_violations;

    pthread_cond_signal(&manager->cond_alert);
    pthread_mutex_unlock(&manager->mutex);

    area_sim->flights_runtime[flight_i].status.safety_violation = 1;
    area_sim->flights_runtime[flight_j].status.safety_violation = 1;

    if (area_sim->flights_runtime[flight_i].pid > 0) {
        (void)kill(area_sim->flights_runtime[flight_i].pid, SIGUSR1);
    }
    if (area_sim->flights_runtime[flight_j].pid > 0) {
        (void)kill(area_sim->flights_runtime[flight_j].pid, SIGUSR1);
    }

    log_violation(area_sim, flight_i, flight_j, event.timestamp);
    return total_violations >= area_sim->config.safety_thresholds.critical_threshold
        ? SAFETY_SCAN_ABORT
        : SAFETY_SCAN_CLEAR;
}

static int scan_shared_memory(area_simulation_t *area_sim) {
    for (size_t i = 0; i + 1 < area_sim->n_simulations; i++) {
        flight_runtime_t *runtime_i = &area_sim->flights_runtime[i];

        if (flight_has_finished(runtime_i) || !runtime_i->flight_snapshot) {
            continue;
        }

        for (size_t j = i + 1; j < area_sim->n_simulations; j++) {
            flight_runtime_t *runtime_j = &area_sim->flights_runtime[j];
            int enqueue_result;

            if (flight_has_finished(runtime_j) || !runtime_j->flight_snapshot) {
                continue;
            }

            if (!safety_check(runtime_i->flight_snapshot,
                              runtime_j->flight_snapshot,
                              &area_sim->config.safety_thresholds)) {
                continue;
            }

            enqueue_result = enqueue_violation(
                area_sim,
                i,
                j,
                runtime_i->flight_snapshot,
                runtime_j->flight_snapshot
            );
            if (enqueue_result != SAFETY_SCAN_CLEAR) {
                return enqueue_result;
            }
        }
    }

    return SAFETY_SCAN_CLEAR;
}

void* safety_thread_func(void* arg) {
    area_simulation_t *area_sim = (area_simulation_t*)arg;
    safety_thread_manager_t *manager = &area_sim->safety_manager;

    for (;;) {
        size_t generation;
        int scan_result;

        pthread_mutex_lock(&manager->mutex);
        while (manager->completed_generation == manager->requested_generation &&
               !manager->stop_requested) {
            pthread_cond_wait(&manager->scan_requested, &manager->mutex);
        }

        if (manager->stop_requested) {
            pthread_mutex_unlock(&manager->mutex);
            break;
        }

        generation = manager->requested_generation;
        pthread_mutex_unlock(&manager->mutex);

        scan_result = scan_shared_memory(area_sim);

        pthread_mutex_lock(&manager->mutex);
        if (scan_result == SAFETY_SCAN_ABORT) {
            manager->abort_requested = 1;
        }
        manager->completed_generation = generation;
        pthread_cond_broadcast(&manager->scan_completed);
        pthread_mutex_unlock(&manager->mutex);
    }

    return NULL;
}

void* report_thread_func(void* arg) {
    area_simulation_t *area_sim = (area_simulation_t*)arg;
    violation_manager_t *manager = &area_sim->violation_manager;

    for (;;) {
        violations_t event;
        int generate_final_report;
        const char *report_path;

        pthread_mutex_lock(&manager->mutex);
        while (manager->pending_count == 0 && !manager->stop_reporting) {
            pthread_cond_wait(&manager->cond_alert, &manager->mutex);
        }

        if (manager->pending_count == 0 && manager->stop_reporting) {
            generate_final_report = manager->generate_final_report;
            report_path = manager->report_path;
            pthread_mutex_unlock(&manager->mutex);

            if (generate_final_report) {
                int result = generate_simulation_report(area_sim, report_path);

                pthread_mutex_lock(&manager->mutex);
                manager->report_result = result;
                pthread_mutex_unlock(&manager->mutex);
            }
            break;
        }

        event = manager->pending_events[manager->pending_head];
        manager->pending_head = (manager->pending_head + 1) % manager->capacity;
        manager->pending_count--;

        if (manager->current_count < manager->capacity) {
            manager->violations_array[manager->current_count] = event;
            manager->current_count++;
        }

        pthread_mutex_unlock(&manager->mutex);
    }

    return NULL;
}

int init_parent_thread_state(area_simulation_t* area_sim) {
    violation_manager_t *violations;
    safety_thread_manager_t *safety;
    size_t capacity;

    if (!area_sim) {
        return FAIL_CODE;
    }

    violations = &area_sim->violation_manager;
    safety = &area_sim->safety_manager;
    capacity = area_sim->config.safety_thresholds.critical_threshold;
    if (capacity == 0) {
        return FAIL_CODE;
    }

    violations->violations_array = calloc(capacity, sizeof(violations_t));
    violations->pending_events = calloc(capacity, sizeof(violations_t));
    if (!violations->violations_array || !violations->pending_events) {
        free(violations->violations_array);
        free(violations->pending_events);
        violations->violations_array = NULL;
        violations->pending_events = NULL;
        return FAIL_CODE;
    }
    violations->capacity = capacity;
    violations->report_result = FAIL_CODE;

    if (pthread_mutex_init(&violations->mutex, NULL) != 0) {
        goto fail_allocations;
    }
    if (pthread_cond_init(&violations->cond_alert, NULL) != 0) {
        pthread_mutex_destroy(&violations->mutex);
        goto fail_allocations;
    }
    if (pthread_mutex_init(&safety->mutex, NULL) != 0) {
        pthread_cond_destroy(&violations->cond_alert);
        pthread_mutex_destroy(&violations->mutex);
        goto fail_allocations;
    }
    if (pthread_cond_init(&safety->scan_requested, NULL) != 0) {
        pthread_mutex_destroy(&safety->mutex);
        pthread_cond_destroy(&violations->cond_alert);
        pthread_mutex_destroy(&violations->mutex);
        goto fail_allocations;
    }
    if (pthread_cond_init(&safety->scan_completed, NULL) != 0) {
        pthread_cond_destroy(&safety->scan_requested);
        pthread_mutex_destroy(&safety->mutex);
        pthread_cond_destroy(&violations->cond_alert);
        pthread_mutex_destroy(&violations->mutex);
        goto fail_allocations;
    }

    area_sim->thread_state_initialized = 1;
    return SUCCESS_CODE;

fail_allocations:
    free(violations->violations_array);
    free(violations->pending_events);
    violations->violations_array = NULL;
    violations->pending_events = NULL;
    return FAIL_CODE;
}

int start_parent_threads(area_simulation_t* area_sim) {
    if (!area_sim) {
        return FAIL_CODE;
    }

    if (!area_sim->thread_state_initialized &&
        init_parent_thread_state(area_sim) != SUCCESS_CODE) {
        return FAIL_CODE;
    }

    if (pthread_create(&area_sim->report_thread, NULL, report_thread_func, area_sim) != 0) {
        return FAIL_CODE;
    }
    area_sim->report_thread_started = 1;

    if (pthread_create(&area_sim->safety_thread, NULL, safety_thread_func, area_sim) != 0) {
        pthread_mutex_lock(&area_sim->violation_manager.mutex);
        area_sim->violation_manager.stop_reporting = 1;
        pthread_cond_broadcast(&area_sim->violation_manager.cond_alert);
        pthread_mutex_unlock(&area_sim->violation_manager.mutex);
        pthread_join(area_sim->report_thread, NULL);
        area_sim->report_thread_started = 0;
        return FAIL_CODE;
    }
    area_sim->safety_thread_started = 1;

    return SUCCESS_CODE;
}

int request_safety_scan(area_simulation_t* area_sim) {
    safety_thread_manager_t *manager;
    size_t generation;
    int abort_requested;

    if (!area_sim || !area_sim->safety_thread_started) {
        return SAFETY_SCAN_ERROR;
    }

    manager = &area_sim->safety_manager;
    pthread_mutex_lock(&manager->mutex);

    if (manager->stop_requested) {
        pthread_mutex_unlock(&manager->mutex);
        return SAFETY_SCAN_ERROR;
    }

    generation = ++manager->requested_generation;
    pthread_cond_signal(&manager->scan_requested);

    while (manager->completed_generation < generation &&
           !manager->stop_requested) {
        pthread_cond_wait(&manager->scan_completed, &manager->mutex);
    }

    if (manager->stop_requested &&
        manager->completed_generation < generation) {
        pthread_mutex_unlock(&manager->mutex);
        return SAFETY_SCAN_ERROR;
    }

    abort_requested = manager->abort_requested;
    pthread_mutex_unlock(&manager->mutex);

    return abort_requested ? SAFETY_SCAN_ABORT : SAFETY_SCAN_CLEAR;
}

void stop_parent_threads(area_simulation_t* area_sim) {
    if (!area_sim || !area_sim->thread_state_initialized) {
        return;
    }

    if (area_sim->safety_thread_started) {
        pthread_mutex_lock(&area_sim->safety_manager.mutex);
        area_sim->safety_manager.stop_requested = 1;
        pthread_cond_broadcast(&area_sim->safety_manager.scan_requested);
        pthread_cond_broadcast(&area_sim->safety_manager.scan_completed);
        pthread_mutex_unlock(&area_sim->safety_manager.mutex);

        pthread_join(area_sim->safety_thread, NULL);
        area_sim->safety_thread_started = 0;
    }

    if (area_sim->report_thread_started) {
        pthread_mutex_lock(&area_sim->violation_manager.mutex);
        area_sim->violation_manager.stop_reporting = 1;
        pthread_cond_broadcast(&area_sim->violation_manager.cond_alert);
        pthread_mutex_unlock(&area_sim->violation_manager.mutex);

        pthread_join(area_sim->report_thread, NULL);
        area_sim->report_thread_started = 0;
    }
}

int finalize_parent_threads(area_simulation_t* area_sim, const char* report_path) {
    int report_result;

    if (!area_sim || !report_path || !area_sim->thread_state_initialized ||
        !area_sim->report_thread_started) {
        return FAIL_CODE;
    }

    if (area_sim->safety_thread_started) {
        pthread_mutex_lock(&area_sim->safety_manager.mutex);
        area_sim->safety_manager.stop_requested = 1;
        pthread_cond_broadcast(&area_sim->safety_manager.scan_requested);
        pthread_cond_broadcast(&area_sim->safety_manager.scan_completed);
        pthread_mutex_unlock(&area_sim->safety_manager.mutex);

        pthread_join(area_sim->safety_thread, NULL);
        area_sim->safety_thread_started = 0;
    }

    pthread_mutex_lock(&area_sim->violation_manager.mutex);
    area_sim->violation_manager.report_path = report_path;
    area_sim->violation_manager.generate_final_report = 1;
    area_sim->violation_manager.stop_reporting = 1;
    pthread_cond_broadcast(&area_sim->violation_manager.cond_alert);
    pthread_mutex_unlock(&area_sim->violation_manager.mutex);

    pthread_join(area_sim->report_thread, NULL);
    area_sim->report_thread_started = 0;

    pthread_mutex_lock(&area_sim->violation_manager.mutex);
    report_result = area_sim->violation_manager.report_result;
    pthread_mutex_unlock(&area_sim->violation_manager.mutex);
    return report_result;
}

void destroy_parent_thread_state(area_simulation_t* area_sim) {
    if (!area_sim || !area_sim->thread_state_initialized) {
        return;
    }

    stop_parent_threads(area_sim);

    pthread_cond_destroy(&area_sim->safety_manager.scan_completed);
    pthread_cond_destroy(&area_sim->safety_manager.scan_requested);
    pthread_mutex_destroy(&area_sim->safety_manager.mutex);
    pthread_cond_destroy(&area_sim->violation_manager.cond_alert);
    pthread_mutex_destroy(&area_sim->violation_manager.mutex);

    free(area_sim->violation_manager.pending_events);
    free(area_sim->violation_manager.violations_array);
    area_sim->violation_manager.pending_events = NULL;
    area_sim->violation_manager.violations_array = NULL;
    area_sim->thread_state_initialized = 0;
}
