#include "../include/engine/simulation.h"
#include "../include/engine/area_simulation_controller.h"

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <math.h>
#include <errno.h>
#include "../include/utils/constants.h"

volatile sig_atomic_t violation_alert = 0;
volatile sig_atomic_t terminate_request = 0;

void handle_sigterm(int signum){
    (void) signum;
    terminate_request = 1;
}

void handle_usr1_signal(int signum) {
    (void) signum;
    violation_alert = 1;
}

void create_signal_configuration(struct sigaction* act, struct sigaction* sa_term){
    memset(act, 0, sizeof(struct sigaction));
    act->sa_handler = handle_usr1_signal;
    act->sa_flags = SA_RESTART;
    sigemptyset(&act->sa_mask);
    
    sigaddset(&act->sa_mask, SIGUSR2);
    sigaddset(&act->sa_mask,SIGTERM);
    if(sigaction(SIGUSR1,act,NULL) == -1){
        perror("Error configuring signal handlers!");
        _exit(EXIT_FAILURE);
    }

    memset(sa_term, 0, sizeof(struct sigaction));
    sa_term->sa_handler = handle_sigterm;
    sigemptyset(&sa_term->sa_mask);
    if(sigaction(SIGTERM,sa_term,NULL) == -1){
        perror("Error configuring signal handlers!");
        _exit(EXIT_FAILURE);
    }

}

int create_simulation(simulation_t* sim, const flight_t flight, time_t start_time, size_t time_step, simulation_snapshot_t* shared_snapshot, const char* sem_flight_name, const char* sem_controller_name){
    sim->current_time = start_time;
    sim->time_step = time_step;
    sim->flight = flight;
    sim->shared_snapshot = shared_snapshot;

    strncpy(sim->sem_flight.name, sem_flight_name, sizeof(sim->sem_flight.name) - 1);
    strncpy(sim->sem_controller.name, sem_controller_name, sizeof(sim->sem_controller.name) - 1);

    sim->sem_flight.sem = sem_open(sem_flight_name, 0);
    sim->sem_controller.sem = sem_open(sem_controller_name, 0);

    if (sim->sem_flight.sem == SEM_FAILED || sim->sem_controller.sem == SEM_FAILED) {
        perror("Failed to open named semaphores in child simulation");
        return FAIL_CODE;
    }

    return SUCCESS_CODE;
}

void update_physics(flight_t* flight, size_t time_step){

    //TODO: Still need to validate this condition
    if (flight->current_status == FLIGHT_STATUS_WAITING) {
        flight->current_status = FLIGHT_STATUS_IN_AIR;
    }

    segment_t *current_segment = &flight->segments[flight->current_mode];

    // Getting correct profile based on current altitude
    int best_profile = 0;
    for (int i = current_segment->num_profiles - 1; i >= 0; i--) {
        if (flight->current_position.alt >= current_segment->profiles[i].altitude) {
            best_profile = i;
            break;
        }
    }
    current_segment->current_profile_index = best_profile;

    flight_profile_t *current_profile = &current_segment->profiles[best_profile];
    double horizontal_speed = current_profile->speed.vx;
    double vert_speed = current_profile->speed.vz;

    // physics formulas found online
    double dx_deg = current_segment->end_pos.lon - flight->current_position.lon;
    double dy_deg = current_segment->end_pos.lat - flight->current_position.lat;
    double lat_rad = flight->current_position.lat * GEO_DEG_TO_RAD;

    // Convert degree differences to meters
    double dx= dx_deg * cos(lat_rad) * GEO_LATITUDE_TO_METERS;
    double dy = dy_deg * GEO_LATITUDE_TO_METERS;
    double dist = sqrt(dx * dx + dy * dy);

    double vx = 0.0;
    double vy = 0.0;

    if (dist > 0) {
        vx = (dx / dist) * horizontal_speed;
        vy = (dy / dist) * horizontal_speed;
    }
    // end of physics formulas
 
    // Update speed vector
    flight->current_speed.vx = vx;
    flight->current_speed.vy = vy;
    flight->current_speed.vz = vert_speed;

    double delta_lat_deg = (vy * (double)time_step) / GEO_LATITUDE_TO_METERS;
    double delta_lon_deg = (vx * (double)time_step) / (GEO_LATITUDE_TO_METERS * cos(flight->current_position.lat * GEO_DEG_TO_RAD));

    flight->current_position.lat += delta_lat_deg;
    flight->current_position.lon += delta_lon_deg;
    flight->current_position.alt += vert_speed * (double)time_step;

    // Recalculate distance to target END position for transition tracking
    dx_deg = current_segment->end_pos.lon - flight->current_position.lon;
    dy_deg = current_segment->end_pos.lat - flight->current_position.lat;
    lat_rad = flight->current_position.lat * GEO_DEG_TO_RAD;
    dx = dx_deg * cos(lat_rad) * GEO_LATITUDE_TO_METERS;
    dy = dy_deg * GEO_LATITUDE_TO_METERS;
    dist = sqrt(dx * dx + dy * dy);

    // Segment transition tracking
    if (dist <= horizontal_speed * (double)time_step) {
        
        // Verify if plane arrived at the finish of the segment
        flight->current_position.lon = current_segment->end_pos.lon;
        flight->current_position.lat = current_segment->end_pos.lat;

        if (flight->current_mode == FLIGHT_MODE_ASCEND) {
            flight->current_mode = FLIGHT_MODE_CRUISE;
        } else if (flight->current_mode == FLIGHT_MODE_CRUISE) {
            flight->current_mode = FLIGHT_MODE_DESCEND;
        } else if (flight->current_mode == FLIGHT_MODE_DESCEND) {
            // Stop speed vectors when path is completely done
            flight->current_speed.vx = 0;
            flight->current_speed.vy = 0;
            flight->current_speed.vz = 0;
        }
    }

    // Strict Altitude Guardrails (Prevent overshooting limits)
    if (flight->current_mode == FLIGHT_MODE_ASCEND && flight->current_position.alt >= current_segment->end_pos.alt) {
        flight->current_position.alt = current_segment->end_pos.alt;
    }
    else if (flight->current_mode == FLIGHT_MODE_CRUISE) {
        flight->current_position.alt = current_segment->end_pos.alt;
    }
    else if (flight->current_mode == FLIGHT_MODE_DESCEND && flight->current_position.alt <= current_segment->end_pos.alt) {
        flight->current_position.alt = current_segment->end_pos.alt;
    }
}

void run_simulation(simulation_t* sim){
    struct sigaction act;
    struct sigaction sa_term;

    create_signal_configuration(&act, &sa_term);

    // Prevent deadlock: Write initial state (Instant 0) snapshot to shared memory and signal parent
    if (sim->shared_snapshot) {
        sim->shared_snapshot->current_time = sim->current_time;
        sim->shared_snapshot->current_speed = sim->flight.current_speed;
        sim->shared_snapshot->current_position = sim->flight.current_position;
        sim->shared_snapshot->landed = 0;
    }

    if (sem_post(sim->sem_flight.sem) == -1) {
        perror("[SIMULATION] Error posting sem_flight at startup");
        exit(EXIT_FAILURE);
    }

    while (!terminate_request) {
        // Block here waiting for controller to release us for the next time step
        if (sem_wait(sim->sem_controller.sem) == -1) {
            if (errno == EINTR) {
                continue; // retry if interrupted by signal
            }
            perror("[SIMULATION] Error waiting on sem_controller");
            exit(EXIT_FAILURE);
        }

        if (terminate_request) {
            break;
        }

        if (violation_alert) {
            violation_alert = 0; // reset flag
            char buf[128];
            int len = snprintf(
                buf,
                sizeof(buf),
                "[WARNING!] Proximity violation found for this aircraft! PID: %d\n",
                getpid()
            );
            write(STDERR_FILENO, buf, len);
        }

        update_physics(&(sim->flight), sim->time_step);
        sim->current_time += sim->time_step;

        int is_landed = 0;
        if (sim->flight.current_mode == FLIGHT_MODE_DESCEND &&
            sim->flight.current_position.alt <= sim->flight.segments[FLIGHT_MODE_DESCEND].end_pos.alt) {
            is_landed = 1;
        }

        // Write snapshot to the shared memory slot
        if (sim->shared_snapshot) {
            sim->shared_snapshot->current_time = sim->current_time;
            sim->shared_snapshot->current_speed = sim->flight.current_speed;
            sim->shared_snapshot->current_position = sim->flight.current_position;
            sim->shared_snapshot->landed = is_landed;
        }

        // Signal completion of this step to parent
        if (sem_post(sim->sem_flight.sem) == -1) {
            perror("[SIMULATION] Error posting sem_flight");
            exit(EXIT_FAILURE);
        }

        if (is_landed) {
            break; // Breaks loop, allowing clean exit
        }
    }

    // Cleanup named semaphores in child context
    sem_close(sim->sem_flight.sem);
    sem_close(sim->sem_controller.sem);
    exit(EXIT_SUCCESS);
}
