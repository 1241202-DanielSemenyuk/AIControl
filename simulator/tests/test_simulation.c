#include "unity.h"
#include "../include/engine/simulation.h"
#include "../include/core/flight.h"
#include <string.h>
#include <stdlib.h>
#include <sys/mman.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>
#include <fcntl.h>

void update_physics(flight_t* flight, size_t dt);

extern volatile sig_atomic_t violation_alert;
extern volatile sig_atomic_t terminate_request;

void setUp(void) {
    violation_alert = 0;
    terminate_request = 0;
}
void tearDown(void) {}

void test_update_physics_status_change(void) {
    flight_t flight;
    memset(&flight, 0, sizeof(flight_t));
    
    flight.current_status = FLIGHT_STATUS_WAITING;
    flight.current_mode = FLIGHT_MODE_ASCEND;
    flight.segments[0].num_profiles = 1;
    flight.segments[0].profiles[0].speed.vx = 100.0f;
    flight.segments[0].profiles[0].speed.vz = 10.0f;
    
    update_physics(&flight, 1);
    
    TEST_ASSERT_EQUAL_INT(FLIGHT_STATUS_IN_AIR, flight.current_status);
}

void test_update_physics_movement(void) {
    flight_t flight;
    memset(&flight, 0, sizeof(flight_t));
    
    flight.current_status = FLIGHT_STATUS_IN_AIR;
    flight.current_mode = FLIGHT_MODE_ASCEND;
    
    // Set current position
    flight.current_position.lat = 0.0f;
    flight.current_position.lon = 0.0f;
    flight.current_position.alt = 0.0f;
    
    // Setup segment
    flight.segments[FLIGHT_MODE_ASCEND].num_profiles = 1;
    flight.segments[FLIGHT_MODE_ASCEND].end_pos.lat = 1.0f;
    flight.segments[FLIGHT_MODE_ASCEND].end_pos.lon = 1.0f;
    flight.segments[FLIGHT_MODE_ASCEND].end_pos.alt = 1000.0f;
    
    flight.segments[FLIGHT_MODE_ASCEND].profiles[0].altitude = 0.0f;
    flight.segments[FLIGHT_MODE_ASCEND].profiles[0].speed.vx = 250.0f; // horizontal speed
    flight.segments[FLIGHT_MODE_ASCEND].profiles[0].speed.vz = 10.0f;  // vertical speed
    
    size_t dt = 1; // 1 second
    
    update_physics(&flight, dt);
    
    double expected_delta_deg = (250.0 / sqrt(2.0)) / 111320.0;
    
    TEST_ASSERT_EQUAL_FLOAT(10.0f, flight.current_position.alt);
    TEST_ASSERT_FLOAT_WITHIN(1e-6, expected_delta_deg, flight.current_position.lat);
    TEST_ASSERT_FLOAT_WITHIN(1e-6, expected_delta_deg, flight.current_position.lon);
}

void test_update_physics_segment_transition(void) {
    flight_t flight;
    memset(&flight, 0, sizeof(flight_t));
    
    flight.current_status = FLIGHT_STATUS_IN_AIR;
    flight.current_mode = FLIGHT_MODE_ASCEND;
    
    // Set position very close to target so it transitions
    flight.current_position.lat = 0.9999f;
    flight.current_position.lon = 0.0f;
    flight.current_position.alt = 999.0f;
    
    flight.segments[FLIGHT_MODE_ASCEND].num_profiles = 1;
    flight.segments[FLIGHT_MODE_ASCEND].end_pos.lat = 1.0f;
    flight.segments[FLIGHT_MODE_ASCEND].end_pos.lon = 0.0f;
    flight.segments[FLIGHT_MODE_ASCEND].end_pos.alt = 1000.0f;
    
    flight.segments[FLIGHT_MODE_ASCEND].profiles[0].altitude = 0.0f;
    flight.segments[FLIGHT_MODE_ASCEND].profiles[0].speed.vx = 250.0f;
    flight.segments[FLIGHT_MODE_ASCEND].profiles[0].speed.vz = 10.0f;
    
    // Big dt to ensure it overshoots and triggers transition
    update_physics(&flight, 100);
    
    TEST_ASSERT_EQUAL_INT(FLIGHT_MODE_CRUISE, flight.current_mode);
    TEST_ASSERT_EQUAL_FLOAT(1.0f, flight.current_position.lat);
    TEST_ASSERT_EQUAL_FLOAT(0.0f, flight.current_position.lon);
    TEST_ASSERT_EQUAL_FLOAT(1000.0f, flight.current_position.alt); // should snap to end_pos.alt
}

/**
 * Test: Verifies if SIGUSR1 handler works as intended
 */
void test_handle_usr1_signal_sets_flag(void) {
    handle_usr1_signal(SIGUSR1);

    TEST_ASSERT_EQUAL_INT(1, violation_alert);
}

/**
 * Test: Verifies if SIGTERM handler works as intended
 */
void test_handle_sigterm_sets_flag(void) {
    handle_sigterm(SIGTERM);
    TEST_ASSERT_EQUAL_INT(1, terminate_request);
}

/**
 * Test: Verifies if signal configuration function correctly configures signal handling
 * 
 */
void test_signal_configuration_setup(void) {
    struct sigaction act, sa_term;
    
    create_signal_configuration(&act, &sa_term);

    TEST_ASSERT_TRUE(act.sa_flags & SA_RESTART);
    
    TEST_ASSERT_INT_WITHIN(0, 1, sigismember(&act.sa_mask, SIGTERM));
    TEST_ASSERT_INT_WITHIN(0, 1, sigismember(&act.sa_mask, SIGUSR2));
}

/**
 * Test: Tests simulation_t struct initialization 
 */
void test_create_simulation_initialization(void) {
    simulation_t sim;
    flight_t flight;
    memset(&flight, 0, sizeof(flight_t));
    strcpy(flight.designator, "TST123");
    simulation_snapshot_t shm_snap;
    memset(&shm_snap, 0, sizeof(shm_snap));

    // Open dummy named semaphores for testing so they exist when create_simulation runs
    sem_unlink("/test_sem_flight_init");
    sem_unlink("/test_sem_controller_init");
    sem_t *sem_f = sem_open("/test_sem_flight_init", O_CREAT, 0666, 0);
    sem_t *sem_c = sem_open("/test_sem_controller_init", O_CREAT, 0666, 0);
    TEST_ASSERT_TRUE(sem_f != SEM_FAILED);
    TEST_ASSERT_TRUE(sem_c != SEM_FAILED);

    int result = create_simulation(&sim, flight, 100, 1, &shm_snap, "/test_sem_flight_init", "/test_sem_controller_init");

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);

    TEST_ASSERT_EQUAL_INT(100, sim.current_time);
    TEST_ASSERT_EQUAL_INT(1, sim.time_step);
    TEST_ASSERT_EQUAL_STRING("TST123", sim.flight.designator);
    TEST_ASSERT_NOT_NULL(sim.shared_snapshot);
    TEST_ASSERT_EQUAL_STRING("/test_sem_flight_init", sim.sem_flight.name);
    TEST_ASSERT_EQUAL_STRING("/test_sem_controller_init", sim.sem_controller.name);
    TEST_ASSERT_TRUE(sim.sem_flight.sem != SEM_FAILED);
    TEST_ASSERT_TRUE(sim.sem_controller.sem != SEM_FAILED);

    sem_close(sim.sem_flight.sem);
    sem_close(sim.sem_controller.sem);
    sem_close(sem_f);
    sem_close(sem_c);
    sem_unlink("/test_sem_flight_init");
    sem_unlink("/test_sem_controller_init");
}

void test_run_simulation_semaphore_flow(void) {
    flight_t flight;
    memset(&flight, 0, sizeof(flight_t));
    strcpy(flight.designator, "TST456");
    flight.current_status = FLIGHT_STATUS_IN_AIR;
    flight.current_mode = FLIGHT_MODE_DESCEND;
    flight.current_position.lat = 41.0f;
    flight.current_position.lon = -8.0f;
    flight.current_position.alt = 0.0f;

    flight.segments[FLIGHT_MODE_DESCEND].num_profiles = 1;
    flight.segments[FLIGHT_MODE_DESCEND].end_pos.lat = 41.0f;
    flight.segments[FLIGHT_MODE_DESCEND].end_pos.lon = -8.0f;
    flight.segments[FLIGHT_MODE_DESCEND].end_pos.alt = 0.0f;
    flight.segments[FLIGHT_MODE_DESCEND].profiles[0].altitude = 0.0f;
    flight.segments[FLIGHT_MODE_DESCEND].profiles[0].speed.vx = 0.0f;
    flight.segments[FLIGHT_MODE_DESCEND].profiles[0].speed.vz = 0.0f;

    // Use standard POSIX Shared Memory to share state between parent and child processes
    const char *shm_name = "/test_shm_run";
    shm_unlink(shm_name);
    int shm_fd = shm_open(shm_name, O_CREAT | O_RDWR, 0666);
    TEST_ASSERT_TRUE(shm_fd != -1);
    TEST_ASSERT_EQUAL_INT(0, ftruncate(shm_fd, sizeof(simulation_snapshot_t)));

    simulation_snapshot_t *shm_snap = mmap(NULL, sizeof(simulation_snapshot_t),
                                           PROT_READ | PROT_WRITE,
                                           MAP_SHARED, shm_fd, 0);
    TEST_ASSERT_TRUE(shm_snap != MAP_FAILED);
    memset(shm_snap, 0, sizeof(simulation_snapshot_t));

    const char *sem_f_name = "/test_sem_flight_run";
    const char *sem_c_name = "/test_sem_controller_run";
    sem_unlink(sem_f_name);
    sem_unlink(sem_c_name);

    sem_t *parent_sem_f = sem_open(sem_f_name, O_CREAT, 0666, 0);
    sem_t *parent_sem_c = sem_open(sem_c_name, O_CREAT, 0666, 0);
    TEST_ASSERT_TRUE(parent_sem_f != SEM_FAILED);
    TEST_ASSERT_TRUE(parent_sem_c != SEM_FAILED);

    pid_t pid = fork();
    TEST_ASSERT_TRUE(pid >= 0);

    if (pid == 0) {
        // Child process context:
        // Close parent's descriptor references before re-opening
        sem_close(parent_sem_f);
        sem_close(parent_sem_c);

        simulation_t sim;
        memset(&sim, 0, sizeof(simulation_t));
        if (create_simulation(&sim, flight, 100, 1, shm_snap, sem_f_name, sem_c_name) != SUCCESS_CODE) {
            exit(EXIT_FAILURE);
        }
        run_simulation(&sim);
    } else {
        // Parent (Test runner) context:
        // 1. Wait for child to write initial state and post sem_flight
        TEST_ASSERT_EQUAL_INT(0, sem_wait(parent_sem_f));
        TEST_ASSERT_EQUAL_INT(100, shm_snap->current_time);
        TEST_ASSERT_EQUAL_FLOAT(0.0f, shm_snap->current_position.alt);

        // 2. Post sem_controller to release the child for its first physics tick
        TEST_ASSERT_EQUAL_INT(0, sem_post(parent_sem_c));

        // 3. Wait for child to write the tick K snapshot and post sem_flight
        TEST_ASSERT_EQUAL_INT(0, sem_wait(parent_sem_f));
        TEST_ASSERT_EQUAL_INT(101, shm_snap->current_time);

        // 4. Reap child exit status
        int status;
        TEST_ASSERT_EQUAL_INT(pid, waitpid(pid, &status, 0));
        TEST_ASSERT_TRUE(WIFEXITED(status));
        TEST_ASSERT_EQUAL_INT(EXIT_SUCCESS, WEXITSTATUS(status));

        // Cleanup
        sem_close(parent_sem_f);
        sem_close(parent_sem_c);
        sem_unlink(sem_f_name);
        sem_unlink(sem_c_name);
        munmap(shm_snap, sizeof(simulation_snapshot_t));
        close(shm_fd);
        shm_unlink(shm_name);
    }
}

void test_update_physics_descend_clamps_to_runway_altitude(void) {
    flight_t flight;
    memset(&flight, 0, sizeof(flight_t));

    flight.current_status = FLIGHT_STATUS_IN_AIR;
    flight.current_mode = FLIGHT_MODE_DESCEND;
    flight.current_position.lat = 41.0f;
    flight.current_position.lon = -8.0f;
    flight.current_position.alt = 50.0f;

    flight.segments[FLIGHT_MODE_DESCEND].num_profiles = 1;
    flight.segments[FLIGHT_MODE_DESCEND].end_pos.lat = 41.0f;
    flight.segments[FLIGHT_MODE_DESCEND].end_pos.lon = -8.0f;
    flight.segments[FLIGHT_MODE_DESCEND].end_pos.alt = 0.0f;
    flight.segments[FLIGHT_MODE_DESCEND].profiles[0].altitude = 0.0f;
    flight.segments[FLIGHT_MODE_DESCEND].profiles[0].speed.vx = 0.0f;
    flight.segments[FLIGHT_MODE_DESCEND].profiles[0].speed.vz = -30.0f;

    update_physics(&flight, 5);

    TEST_ASSERT_EQUAL_FLOAT(0.0f, flight.current_position.alt);
}

int main(void) {
    UNITY_BEGIN();
    RUN_TEST(test_update_physics_status_change);
    RUN_TEST(test_update_physics_movement);
    RUN_TEST(test_update_physics_segment_transition);
    RUN_TEST(test_handle_usr1_signal_sets_flag);
    RUN_TEST(test_handle_sigterm_sets_flag);
    RUN_TEST(test_signal_configuration_setup);
    RUN_TEST(test_create_simulation_initialization);
    RUN_TEST(test_run_simulation_semaphore_flow);
    RUN_TEST(test_update_physics_descend_clamps_to_runway_altitude);
    return UNITY_END();
}
