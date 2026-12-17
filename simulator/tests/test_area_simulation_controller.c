#include "unity.h"
#define UNITY_INCLUDE_DOUBLE
#include "../include/engine/area_simulation_controller.h"
#include "../include/utils/constants.h"
#include <stdlib.h>
#include <string.h>
#include <sys/mman.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>
#include <fcntl.h>
#include <signal.h>
#include <errno.h>
#include <time.h>

// Forward declaration of internal function tested here
int collect_snapshots_for_step(area_simulation_t *area_sim, int *active_flights);

void setUp(void) {}
void tearDown(void) {}

/**
 * Test: Initialization of area simulation
 */
void test_init_area_simulation(void) {
    area_simulation_t area_sim;
    configuration_t config;
    init_default_config(&config);
    size_t n_flights = 5;

    int result = init_area_simulation(&area_sim, &config, n_flights);

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);
    TEST_ASSERT_EQUAL_INT(n_flights, area_sim.n_simulations);
    TEST_ASSERT_NOT_NULL(area_sim.flights_runtime);
    
    cleanup_area_simulation(&area_sim);
}

/**
 * Test: Initialization with zero flights
 */
void test_init_area_simulation_zero_flights(void) {
    
    area_simulation_t area_sim;
    configuration_t config;
    init_default_config(&config);
    size_t n_flights = 0;

    
    int result = init_area_simulation(&area_sim, &config, n_flights);

    
    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);
    
    
    
    cleanup_area_simulation(&area_sim);
}

/**
 * Test: Security check when there´s a violation
 */
void test_safety_check_detection(void) {
    simulation_snapshot_t snap1, snap2;
    safety_thresholds_t thresholds = {150.0f, 20.0f, 1};
    
    // Plane 1
    snap1.current_position.lat = 41.0;
    snap1.current_position.lon = -8.0;
    snap1.current_position.alt = 1000.0;
    
    // Plane 2 really close
    snap2.current_position.lat = 41.0001; 
    snap2.current_position.lon = -8.0;
    snap2.current_position.alt = 1010.0;

    // Must return 1
    TEST_ASSERT_EQUAL_INT(1, safety_check(&snap1, &snap2, &thresholds));
}

/**
 * Test: Security check when there´s no violation
 */
void test_safety_check_no_violation(void) {
    simulation_snapshot_t snap1, snap2;
    safety_thresholds_t thresholds = {150.0f, 20.0f, 1};
    
    snap1.current_position.lat = 41.0;
    snap1.current_position.lon = -8.0;
    snap1.current_position.alt = 1000.0;
    
    // Plane 2 on a safe distance
    snap2.current_position.lat = 42.0; 
    snap2.current_position.lon = -9.0;
    snap2.current_position.alt = 2000.0;

    TEST_ASSERT_EQUAL_INT(0, safety_check(&snap1, &snap2, &thresholds));
}


/**
 * Test: Snapshot cleaning test
 * Guarantees that cleanup func does not crash and works as expected
 */
void test_cleanup_with_snapshots(void) {
    area_simulation_t area_sim;
    configuration_t config;
    init_default_config(&config);
    
    init_area_simulation(&area_sim, &config, 1);
   
    area_sim.flights_runtime[0].report.count = 1;
    area_sim.flights_runtime[0].report.snapshots = (simulation_snapshot_t*)malloc(sizeof(simulation_snapshot_t));

    
    cleanup_area_simulation(&area_sim);
    

    TEST_PASS();
}

/**
 * Test: Horizontal distance calulated correctly
 */
void test_calculate_horizontal_distance_logic(void) {
    position_t p1 = {41.0, -8.0, 1000};
    position_t p2 = {41.0, -8.0, 5000}; // same lat/lon different altitudes
    
    double dist = calculate_horizontal_distance(p1, p2);
    
    // Must be 0 regardless of altitude
    TEST_ASSERT_EQUAL_DOUBLE(0.0, dist);
}

/**
 * Test: collect_snapshots_for_step does not block when child crashed/terminated by signal
 */
void test_collect_snapshots_crashed_child_no_deadlock(void) {
    const char *shm_name = "/test_shm_crash";
    const char *sem_f_name = "/test_sem_flight_crash";
    const char *sem_c_name = "/test_sem_controller_crash";

    shm_unlink(shm_name);
    sem_unlink(sem_f_name);
    sem_unlink(sem_c_name);

    int shm_fd = shm_open(shm_name, O_CREAT | O_RDWR, 0666);
    TEST_ASSERT_TRUE(shm_fd != -1);
    TEST_ASSERT_EQUAL_INT(0, ftruncate(shm_fd, sizeof(simulation_snapshot_t)));

    simulation_snapshot_t *shm_snap = mmap(NULL, sizeof(simulation_snapshot_t),
                                           PROT_READ | PROT_WRITE,
                                           MAP_SHARED, shm_fd, 0);
    TEST_ASSERT_TRUE(shm_snap != MAP_FAILED);
    memset(shm_snap, 0, sizeof(simulation_snapshot_t));

    sem_t *sem_f = sem_open(sem_f_name, O_CREAT, 0666, 0);
    sem_t *sem_c = sem_open(sem_c_name, O_CREAT, 0666, 0);
    TEST_ASSERT_TRUE(sem_f != SEM_FAILED);
    TEST_ASSERT_TRUE(sem_c != SEM_FAILED);

    area_simulation_t area_sim;
    memset(&area_sim, 0, sizeof(area_simulation_t));
    area_sim.n_simulations = 1;
    area_sim.flights_runtime = calloc(1, sizeof(flight_runtime_t));
    TEST_ASSERT_NOT_NULL(area_sim.flights_runtime);

    flight_runtime_t *runtime = &area_sim.flights_runtime[0];
    runtime->flight_snapshot = shm_snap;
    strncpy(runtime->sem_flight.name, sem_f_name, sizeof(runtime->sem_flight.name) - 1);
    strncpy(runtime->sem_controller.name, sem_c_name, sizeof(runtime->sem_controller.name) - 1);
    runtime->sem_flight.sem = sem_f;
    runtime->sem_controller.sem = sem_c;

    pid_t pid = fork();
    TEST_ASSERT_TRUE(pid >= 0);

    if (pid == 0) {
        // Child context: sleep then exit
        sleep(10);
        exit(EXIT_SUCCESS);
    } else {
        // Parent context
        TEST_ASSERT_EQUAL_INT(0, kill(pid, SIGKILL));
        
        int status;
        TEST_ASSERT_EQUAL_INT(pid, waitpid(pid, &status, 0));

        runtime->pid = 0;
        runtime->status.terminated_by_signal = 1;
        runtime->status.signal_number = SIGKILL;

        int active_flights = 0;
        int result = collect_snapshots_for_step(&area_sim, &active_flights);

        TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);
        TEST_ASSERT_EQUAL_INT(0, active_flights);

        // Cleanup
        sem_close(sem_f);
        sem_close(sem_c);
        sem_unlink(sem_f_name);
        sem_unlink(sem_c_name);
        munmap(shm_snap, sizeof(simulation_snapshot_t));
        close(shm_fd);
        shm_unlink(shm_name);
        free(area_sim.flights_runtime);
    }
}

/**
 * Test: collect_snapshots_for_step drains final snapshot for landed flight
 */
void test_collect_snapshots_drains_landed_flight(void) {
    const char *shm_name = "/test_shm_land";
    const char *sem_f_name = "/test_sem_flight_land";
    const char *sem_c_name = "/test_sem_controller_land";

    shm_unlink(shm_name);
    sem_unlink(sem_f_name);
    sem_unlink(sem_c_name);

    int shm_fd = shm_open(shm_name, O_CREAT | O_RDWR, 0666);
    TEST_ASSERT_TRUE(shm_fd != -1);
    TEST_ASSERT_EQUAL_INT(0, ftruncate(shm_fd, sizeof(simulation_snapshot_t)));

    simulation_snapshot_t *shm_snap = mmap(NULL, sizeof(simulation_snapshot_t),
                                           PROT_READ | PROT_WRITE,
                                           MAP_SHARED, shm_fd, 0);
    TEST_ASSERT_TRUE(shm_snap != MAP_FAILED);
    memset(shm_snap, 0, sizeof(simulation_snapshot_t));

    sem_t *sem_f = sem_open(sem_f_name, O_CREAT, 0666, 0);
    sem_t *sem_c = sem_open(sem_c_name, O_CREAT, 0666, 0);
    TEST_ASSERT_TRUE(sem_f != SEM_FAILED);
    TEST_ASSERT_TRUE(sem_c != SEM_FAILED);

    area_simulation_t area_sim;
    memset(&area_sim, 0, sizeof(area_simulation_t));
    area_sim.n_simulations = 1;
    area_sim.flights_runtime = calloc(1, sizeof(flight_runtime_t));
    TEST_ASSERT_NOT_NULL(area_sim.flights_runtime);

    flight_runtime_t *runtime = &area_sim.flights_runtime[0];
    runtime->flight_snapshot = shm_snap;
    strncpy(runtime->sem_flight.name, sem_f_name, sizeof(runtime->sem_flight.name) - 1);
    strncpy(runtime->sem_controller.name, sem_c_name, sizeof(runtime->sem_controller.name) - 1);
    runtime->sem_flight.sem = sem_f;
    runtime->sem_controller.sem = sem_c;

    pid_t pid = fork();
    TEST_ASSERT_TRUE(pid >= 0);

    if (pid == 0) {
        // Child context
        sem_t *child_sem_f = sem_open(sem_f_name, 0);
        sem_t *child_sem_c = sem_open(sem_c_name, 0);
        if (child_sem_f == SEM_FAILED || child_sem_c == SEM_FAILED) {
            exit(EXIT_FAILURE);
        }

        shm_snap->current_time = 999;
        shm_snap->landed = 1;

        if (sem_post(child_sem_f) == -1) {
            exit(EXIT_FAILURE);
        }

        sem_close(child_sem_f);
        sem_close(child_sem_c);
        exit(EXIT_SUCCESS);
    } else {
        // Parent context
        int status;
        TEST_ASSERT_EQUAL_INT(pid, waitpid(pid, &status, 0));
        TEST_ASSERT_TRUE(WIFEXITED(status));
        TEST_ASSERT_EQUAL_INT(EXIT_SUCCESS, WEXITSTATUS(status));

        runtime->pid = 0;
        runtime->status.exited_normally = 1;

        int active_flights = 0;
        int result = collect_snapshots_for_step(&area_sim, &active_flights);

        TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);
        TEST_ASSERT_EQUAL_INT(1, active_flights);
        TEST_ASSERT_EQUAL_INT(1, runtime->status.landed);
        TEST_ASSERT_EQUAL_INT(1, runtime->report.count);
        TEST_ASSERT_NOT_NULL(runtime->report.snapshots);
        TEST_ASSERT_EQUAL_INT(999, runtime->report.snapshots[0].current_time);
        TEST_ASSERT_EQUAL_INT(1, runtime->report.snapshots[0].landed);

        // Cleanup
        sem_close(sem_f);
        sem_close(sem_c);
        sem_unlink(sem_f_name);
        sem_unlink(sem_c_name);
        munmap(shm_snap, sizeof(simulation_snapshot_t));
        close(shm_fd);
        shm_unlink(shm_name);
        free(runtime->report.snapshots);
        free(area_sim.flights_runtime);
    }
}

/**
 * Test: init_area_simulation clears stale semaphores from previous aborted runs
 */
void test_init_area_simulation_clears_stale_semaphores(void) {
    const char *sem_f_name = "/sem_flight_0";
    const char *sem_c_name = "/sem_controller_0";

    sem_unlink(sem_f_name);
    sem_unlink(sem_c_name);

    sem_t *stale_f = sem_open(sem_f_name, O_CREAT, 0666, 5);
    sem_t *stale_c = sem_open(sem_c_name, O_CREAT, 0666, 5);
    TEST_ASSERT_TRUE(stale_f != SEM_FAILED);
    TEST_ASSERT_TRUE(stale_c != SEM_FAILED);

    sem_close(stale_f);
    sem_close(stale_c);

    area_simulation_t area_sim;
    configuration_t config;
    init_default_config(&config);

    int result = init_area_simulation(&area_sim, &config, 1);
    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);

    sem_t *opened_f = sem_open(sem_f_name, 0);
    sem_t *opened_c = sem_open(sem_c_name, 0);
    TEST_ASSERT_TRUE(opened_f != SEM_FAILED);
    TEST_ASSERT_TRUE(opened_c != SEM_FAILED);

    TEST_ASSERT_EQUAL_INT(-1, sem_trywait(opened_f));
    TEST_ASSERT_EQUAL_INT(EAGAIN, errno);

    TEST_ASSERT_EQUAL_INT(-1, sem_trywait(opened_c));
    TEST_ASSERT_EQUAL_INT(EAGAIN, errno);

    sem_close(opened_f);
    sem_close(opened_c);

    cleanup_area_simulation(&area_sim);
}

/**
 * Test: terminating flights releases children blocked on sem_controller
 */
void test_terminate_all_flights_releases_controller_semaphore(void) {
    const char *sem_name = "/test_sem_controller_terminate";
    area_simulation_t area_sim;
    struct sigaction ignore_sigterm;
    struct timespec poll_delay = {0, 10000000L};
    int ready_pipe[2];
    int status;
    char ready;

    sem_unlink(sem_name);
    sem_t *sem_controller = sem_open(sem_name, O_CREAT, 0666, 0);
    TEST_ASSERT_TRUE(sem_controller != SEM_FAILED);

    memset(&area_sim, 0, sizeof(area_sim));
    area_sim.n_simulations = 1;
    area_sim.flights_runtime = calloc(1, sizeof(flight_runtime_t));
    TEST_ASSERT_NOT_NULL(area_sim.flights_runtime);
    area_sim.flights_runtime[0].sem_controller.sem = sem_controller;
    TEST_ASSERT_EQUAL_INT(0, pipe(ready_pipe));

    pid_t pid = fork();
    TEST_ASSERT_TRUE(pid >= 0);

    if (pid == 0) {
        close(ready_pipe[0]);
        memset(&ignore_sigterm, 0, sizeof(ignore_sigterm));
        ignore_sigterm.sa_handler = SIG_IGN;
        sigemptyset(&ignore_sigterm.sa_mask);
        if (sigaction(SIGTERM, &ignore_sigterm, NULL) == -1) {
            _exit(EXIT_FAILURE);
        }
        if (write(ready_pipe[1], "R", 1) != 1) {
            _exit(EXIT_FAILURE);
        }
        close(ready_pipe[1]);

        if (sem_wait(sem_controller) == -1) {
            _exit(EXIT_FAILURE);
        }
        sem_close(sem_controller);
        _exit(EXIT_SUCCESS);
    }

    close(ready_pipe[1]);
    TEST_ASSERT_EQUAL_INT(1, read(ready_pipe[0], &ready, 1));
    TEST_ASSERT_EQUAL_INT('R', ready);
    close(ready_pipe[0]);

    area_sim.flights_runtime[0].pid = pid;
    terminate_all_flights(&area_sim);

    pid_t wait_result = 0;
    for (int attempt = 0; attempt < 100 && wait_result == 0; attempt++) {
        wait_result = waitpid(pid, &status, WNOHANG);
        if (wait_result == 0) {
            nanosleep(&poll_delay, NULL);
        }
    }

    if (wait_result == 0) {
        kill(pid, SIGKILL);
        waitpid(pid, &status, 0);
    }

    TEST_ASSERT_EQUAL_INT(pid, wait_result);
    TEST_ASSERT_TRUE(WIFEXITED(status));
    TEST_ASSERT_EQUAL_INT(EXIT_SUCCESS, WEXITSTATUS(status));

    sem_close(sem_controller);
    sem_unlink(sem_name);
    free(area_sim.flights_runtime);
}

int main(void) {
    UNITY_BEGIN();
    RUN_TEST(test_init_area_simulation);
    RUN_TEST(test_init_area_simulation_zero_flights);
    RUN_TEST(test_safety_check_detection);
    RUN_TEST(test_safety_check_no_violation);
    RUN_TEST(test_cleanup_with_snapshots);
    RUN_TEST(test_calculate_horizontal_distance_logic);
    RUN_TEST(test_collect_snapshots_crashed_child_no_deadlock);
    RUN_TEST(test_collect_snapshots_drains_landed_flight);
    RUN_TEST(test_init_area_simulation_clears_stale_semaphores);
    RUN_TEST(test_terminate_all_flights_releases_controller_semaphore);
    return UNITY_END();
}
