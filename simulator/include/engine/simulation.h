#define _POSIX_C_SOURCE 200809L
#include "../core/flight.h"
#include <signal.h>
#include <semaphore.h>


#ifndef SIMULATION_H
#define SIMULATION_H


typedef struct {
    time_t current_time;
    speed_vector_t current_speed;
    position_t current_position;
    int landed; // 1 if the flight has landed/finished, 0 otherwise
} simulation_snapshot_t;

typedef struct {
    sem_t *sem;
    char name[64];
} named_semaphore_t;

typedef struct {
    
    time_t current_time;
    size_t time_step;

    simulation_snapshot_t *shared_snapshot; //The child's pointer to the shared memory region, where it writes the snapshot

    named_semaphore_t sem_flight; //Semaphore for this flight to signal the parent
    named_semaphore_t sem_controller; //Semaphore for this flight to signal the parent

    flight_t flight;
} simulation_t;

int create_simulation(simulation_t* sim, const flight_t flight, time_t start_time, size_t time_step, simulation_snapshot_t* shared_snapshot, const char* sem_flight_name, const char* sem_controller_name);
//Creates a simulation_t structure

void create_signal_configuration(struct sigaction* act, struct sigaction* sa_term);
//Creates a signal configuration

void run_simulation(simulation_t* sim);
//Runs the simulation

void update_flight_position(flight_t* flight, size_t time_step);
//Updates the flight position

void handle_usr1_signal(int signum);

void handle_sigterm(int signum);


#endif
