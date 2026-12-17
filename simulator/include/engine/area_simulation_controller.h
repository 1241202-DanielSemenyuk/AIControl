#define _POSIX_C_SOURCE 200809L
#ifndef AREA_SIMULATION_CONTROLLER_H
#define AREA_SIMULATION_CONTROLLER_H

#include <time.h>
#include <sys/types.h>
#include <unistd.h>
#include <signal.h>
#include "../core/area.h"
#include "configuration.h"
#include "simulation.h"
#include "flight_report.h"
#include <pthread.h>
#include <semaphore.h>

// Represents the weather conditions (wind) at a given moment in the simulation.
typedef struct {
    time_t start_time;
    time_t end_time;
    double wind_direction;
    double wind_speed;
} weather_data_t;

typedef struct flight_exit_status {
    char designator[FLIGHT_DESIGNATOR_MAX_LENGTH];
    int exited_normally;
    int exit_code;
    int terminated_by_signal;
    int signal_number;
    int landed;
    int safety_violation;
} flight_exit_status_t;

typedef struct {
    time_t timestamp;
    size_t flight_i;
    size_t flight_j;
    simulation_snapshot_t snapshot_a;
    simulation_snapshot_t snapshot_b;
} violations_t;

typedef struct {
    char designator[FLIGHT_DESIGNATOR_MAX_LENGTH];
    pid_t pid;

    simulation_snapshot_t *flight_snapshot; //Pointer to this flight's snapshot in the shared memory
    named_semaphore_t sem_flight; //Semaphore for this flight to signal the parent
    named_semaphore_t sem_controller; //Semaphore for this flight to signal the parent

    flight_report_t report;
    flight_exit_status_t status;
} flight_runtime_t;

typedef struct {
    violations_t *violations_array; // Array storing all detected safety violations.
    size_t current_count;           // Number of currently stored violations in the array.
    size_t total_violations;        // Total violations detected since the simulation started.
    size_t capacity;

    violations_t *pending_events;
    size_t pending_head;
    size_t pending_count;

    pthread_mutex_t mutex;          // Protects the violation data from simultaneous access.
    pthread_cond_t cond_alert;      // The "bell" to wake up the Report Thread.
    
    int stop_reporting;
    int generate_final_report;
    int report_result;
    const char *report_path;
} violation_manager_t;

typedef struct {
    pthread_mutex_t mutex;
    pthread_cond_t scan_requested;
    pthread_cond_t scan_completed;
    size_t requested_generation;
    size_t completed_generation;
    int stop_requested;
    int abort_requested;
} safety_thread_manager_t;

// Simplifies the creation and management of POSIX Shared Memory regions.
typedef struct {
    int fd;
    char name[256];
    size_t size;
    void *ptr; // Pointer to the mapped shared memory region
} shared_memory_manager_t;


// Manages the overall simulation state and child processes
typedef struct {
    configuration_t config;
    
    time_t current_time;

    int simulation_aborted;

    size_t n_simulations;
    flight_runtime_t *flights_runtime;

    violation_manager_t violation_manager;
    safety_thread_manager_t safety_manager;
    shared_memory_manager_t shm_manager;

    pthread_t safety_thread;
    pthread_t report_thread;
    int thread_state_initialized;
    int safety_thread_started;
    int report_thread_started;
} area_simulation_t;

#define SAFETY_SCAN_CLEAR 0
#define SAFETY_SCAN_ABORT 1
#define SAFETY_SCAN_ERROR -1


// Starts and manages the complete area simulation loop
int run_area_simulation(const configuration_t *config, flight_t *flights, size_t n_flights, const char *report_path);



// Allocates memory and initializes the simulation structure
int init_area_simulation(area_simulation_t* area_sim, const configuration_t* config, size_t n_flights);

// Initializes synchronization state used by the parent worker threads.
int init_parent_thread_state(area_simulation_t* area_sim);

// Starts the safety and report threads. Call only after all flight processes are forked.
int start_parent_threads(area_simulation_t* area_sim);

// Requests one shared-memory safety scan and waits for that generation to complete.
int request_safety_scan(area_simulation_t* area_sim);

// Stops and joins both parent worker threads. Pending report events are drained.
void stop_parent_threads(area_simulation_t* area_sim);

// Drains report events, generates the final report in the report thread, and joins both workers.
int finalize_parent_threads(area_simulation_t* area_sim, const char* report_path);

// Destroys parent-thread synchronization state and event storage.
void destroy_parent_thread_state(area_simulation_t* area_sim);

void* safety_thread_func(void* arg);

void* report_thread_func(void* arg);



// Frees all resources and kills orphan processes
void cleanup_area_simulation(area_simulation_t* area_sim);

// Signals all active flight processes and releases any blocked controller wait.
void terminate_all_flights(const area_simulation_t* area_sim);

// Creates pipes and forks processes for simulation
int create_simulations(area_simulation_t* area_sim, flight_t* flights);


// Child process main simulation loop
void run_flight_simulation(simulation_t* sim);


void terminate_early_and_reap(area_simulation_t* area_sim);

double calculate_horizontal_distance(position_t p1, position_t p2);

int safety_check(simulation_snapshot_t* snapshot1, simulation_snapshot_t* snapshot2, const safety_thresholds_t *thresholds);

#endif
