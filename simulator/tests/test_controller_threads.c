#include "unity.h"

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <sys/stat.h>
#include <time.h>

#include "../include/engine/area_simulation_controller.h"
#include "../include/engine/report_generator.h"
#include "../include/utils/constants.h"

void setUp(void) {}
void tearDown(void) {}

static int setup_thread_test(area_simulation_t *area_sim,
                             simulation_snapshot_t snapshots[2],
                             size_t critical_threshold) {
    memset(area_sim, 0, sizeof(*area_sim));
    memset(snapshots, 0, 2 * sizeof(*snapshots));

    area_sim->config.safety_thresholds.horizontal_safe_distance = 150.0f;
    area_sim->config.safety_thresholds.vertical_safe_distance = 20.0f;
    area_sim->config.safety_thresholds.critical_threshold = critical_threshold;
    area_sim->n_simulations = 2;
    area_sim->flights_runtime = calloc(2, sizeof(flight_runtime_t));
    if (!area_sim->flights_runtime) {
        return FAIL_CODE;
    }

    strcpy(area_sim->flights_runtime[0].designator, "TST001");
    strcpy(area_sim->flights_runtime[1].designator, "TST002");
    area_sim->flights_runtime[0].flight_snapshot = &snapshots[0];
    area_sim->flights_runtime[1].flight_snapshot = &snapshots[1];

    if (init_parent_thread_state(area_sim) != SUCCESS_CODE) {
        free(area_sim->flights_runtime);
        return FAIL_CODE;
    }

    if (start_parent_threads(area_sim) != SUCCESS_CODE) {
        destroy_parent_thread_state(area_sim);
        free(area_sim->flights_runtime);
        return FAIL_CODE;
    }

    return SUCCESS_CODE;
}

static void cleanup_thread_test(area_simulation_t *area_sim) {
    stop_parent_threads(area_sim);
    destroy_parent_thread_state(area_sim);
    free(area_sim->flights_runtime);
}


static void set_conflicting_snapshots(simulation_snapshot_t snapshots[2],
                                      time_t timestamp) {
    snapshots[0].current_time        = timestamp;
    snapshots[0].current_position.lat = 41.0f;
    snapshots[0].current_position.lon = -8.0f;
    snapshots[0].current_position.alt = 1000.0f;

    snapshots[1].current_time        = timestamp;
    snapshots[1].current_position.lat = 41.0001f;   /* ~11 m apart */
    snapshots[1].current_position.lon = -8.0f;
    snapshots[1].current_position.alt = 1010.0f;    /* 10 m vertical gap */
}


void test_parent_starts_two_dedicated_threads(void) {
    area_simulation_t area_sim;
    simulation_snapshot_t snapshots[2];

    TEST_ASSERT_EQUAL_INT(
        SUCCESS_CODE,
        setup_thread_test(&area_sim, snapshots, 2)
    );
    TEST_ASSERT_TRUE(area_sim.safety_thread_started);
    TEST_ASSERT_TRUE(area_sim.report_thread_started);

    cleanup_thread_test(&area_sim);
}

void test_safety_thread_scans_shared_snapshots_and_report_thread_records_event(void) {
    area_simulation_t area_sim;
    simulation_snapshot_t snapshots[2];

    TEST_ASSERT_EQUAL_INT(
        SUCCESS_CODE,
        setup_thread_test(&area_sim, snapshots, 2)
    );

    snapshots[0].current_time = 300;
    snapshots[0].current_position.lat = 41.0f;
    snapshots[0].current_position.lon = -8.0f;
    snapshots[0].current_position.alt = 1000.0f;
    snapshots[1].current_time = 300;
    snapshots[1].current_position.lat = 41.0001f;
    snapshots[1].current_position.lon = -8.0f;
    snapshots[1].current_position.alt = 1010.0f;

    TEST_ASSERT_EQUAL_INT(SAFETY_SCAN_CLEAR, request_safety_scan(&area_sim));
    stop_parent_threads(&area_sim);

    TEST_ASSERT_EQUAL_UINT(1, area_sim.violation_manager.total_violations);
    TEST_ASSERT_EQUAL_UINT(1, area_sim.violation_manager.current_count);
    TEST_ASSERT_EQUAL_INT64(300, area_sim.violation_manager.violations_array[0].timestamp);
    TEST_ASSERT_TRUE(area_sim.flights_runtime[0].status.safety_violation);
    TEST_ASSERT_TRUE(area_sim.flights_runtime[1].status.safety_violation);

    cleanup_thread_test(&area_sim);
}

void test_safety_thread_does_not_report_separated_flights(void) {
    area_simulation_t area_sim;
    simulation_snapshot_t snapshots[2];

    TEST_ASSERT_EQUAL_INT(
        SUCCESS_CODE,
        setup_thread_test(&area_sim, snapshots, 2)
    );

    snapshots[0].current_position.lat = 41.0f;
    snapshots[0].current_position.lon = -8.0f;
    snapshots[0].current_position.alt = 1000.0f;
    snapshots[1].current_position.lat = 42.0f;
    snapshots[1].current_position.lon = -9.0f;
    snapshots[1].current_position.alt = 2000.0f;

    TEST_ASSERT_EQUAL_INT(SAFETY_SCAN_CLEAR, request_safety_scan(&area_sim));
    stop_parent_threads(&area_sim);

    TEST_ASSERT_EQUAL_UINT(0, area_sim.violation_manager.total_violations);
    TEST_ASSERT_EQUAL_UINT(0, area_sim.violation_manager.current_count);

    cleanup_thread_test(&area_sim);
}

void test_safety_thread_requests_abort_at_critical_threshold(void) {
    area_simulation_t area_sim;
    simulation_snapshot_t snapshots[2];

    TEST_ASSERT_EQUAL_INT(
        SUCCESS_CODE,
        setup_thread_test(&area_sim, snapshots, 1)
    );

    snapshots[0].current_position.lat = 41.0f;
    snapshots[0].current_position.lon = -8.0f;
    snapshots[0].current_position.alt = 1000.0f;
    snapshots[1].current_position.lat = 41.0001f;
    snapshots[1].current_position.lon = -8.0f;
    snapshots[1].current_position.alt = 1010.0f;

    TEST_ASSERT_EQUAL_INT(SAFETY_SCAN_ABORT, request_safety_scan(&area_sim));

    cleanup_thread_test(&area_sim);
}

void test_report_thread_generates_final_report_after_draining_events(void) {
    const char *report_path = "/tmp/us106_report_test.txt";
    area_simulation_t area_sim;
    simulation_snapshot_t snapshots[2];
    char report_buffer[4096];
    FILE *report;
    size_t bytes_read;

    TEST_ASSERT_EQUAL_INT(
        SUCCESS_CODE,
        setup_thread_test(&area_sim, snapshots, 2)
    );

    snapshots[0].current_position.lat = 41.0f;
    snapshots[0].current_position.lon = -8.0f;
    snapshots[0].current_position.alt = 1000.0f;
    snapshots[1].current_position.lat = 41.0001f;
    snapshots[1].current_position.lon = -8.0f;
    snapshots[1].current_position.alt = 1010.0f;

    TEST_ASSERT_EQUAL_INT(SAFETY_SCAN_CLEAR, request_safety_scan(&area_sim));
    TEST_ASSERT_EQUAL_INT(
        SUCCESS_CODE,
        finalize_parent_threads(&area_sim, report_path)
    );

    report = fopen(report_path, "r");
    TEST_ASSERT_NOT_NULL(report);
    bytes_read = fread(report_buffer, 1, sizeof(report_buffer) - 1, report);
    report_buffer[bytes_read] = '\0';
    fclose(report);

    TEST_ASSERT_NOT_NULL(strstr(report_buffer, "Total safety violations: 1"));
    TEST_ASSERT_NOT_NULL(strstr(report_buffer, "SAFETY VIOLATION DETECTED"));

    remove(report_path);
    cleanup_thread_test(&area_sim);
}

void test_multiple_queued_violations_processed_in_fifo_order(void) {

    const size_t N = 3;
    const char  *report_path = "/tmp/us107_fifo_order_test.txt";
    area_simulation_t        area_sim;
    simulation_snapshot_t    snapshots[2];
    time_t                   timestamps[3] = {100, 200, 300};

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE,
        setup_thread_test(&area_sim, snapshots, 10));

    for (size_t i = 0; i < N; i++) {
         area_sim.flights_runtime[0].status.landed = 0;
        area_sim.flights_runtime[1].status.landed = 0;

        set_conflicting_snapshots(snapshots, timestamps[i]);
        TEST_ASSERT_EQUAL_INT(SAFETY_SCAN_CLEAR,
            request_safety_scan(&area_sim));
    }

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE,
        finalize_parent_threads(&area_sim, report_path));

    TEST_ASSERT_EQUAL_UINT(N,
        area_sim.violation_manager.current_count);

    for (size_t i = 0; i < N; i++) {
        TEST_ASSERT_EQUAL_INT64(
            timestamps[i],
            area_sim.violation_manager.violations_array[i].timestamp);
    }

    remove(report_path);
    /* finalize already joined the report thread; just destroy state */
    destroy_parent_thread_state(&area_sim);
    free(area_sim.flights_runtime);
}


void test_no_report_file_created_before_finalization(void) {
    const char *report_path = "/tmp/us107_no_early_file_test.txt";
    area_simulation_t     area_sim;
    simulation_snapshot_t snapshots[2];
    struct stat           st;


    remove(report_path);

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE,
        setup_thread_test(&area_sim, snapshots, 10));

    set_conflicting_snapshots(snapshots, 500);
    TEST_ASSERT_EQUAL_INT(SAFETY_SCAN_CLEAR,
        request_safety_scan(&area_sim));
    struct timespec wait = { .tv_sec = 0, .tv_nsec = 60000000L }; /* 60 ms */
    nanosleep(&wait, NULL);

    TEST_ASSERT_EQUAL_INT(-1, stat(report_path, &st));

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE,
        finalize_parent_threads(&area_sim, report_path));

    TEST_ASSERT_EQUAL_INT(0, stat(report_path, &st));
    TEST_ASSERT_GREATER_THAN(0, (int)st.st_size);

    remove(report_path);
    destroy_parent_thread_state(&area_sim);
    free(area_sim.flights_runtime);
}

void test_final_report_generated_after_normal_simulation(void) {
    const char *report_path = "/tmp/us107_normal_run_test.txt";
    area_simulation_t     area_sim;
    simulation_snapshot_t snapshots[2];
    char  buf[4096];
    FILE *f;
    size_t n;

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE,
        setup_thread_test(&area_sim, snapshots, 10));

    
    area_sim.flights_runtime[0].status.landed = 0; 
    area_sim.flights_runtime[1].status.landed = 0;

    set_conflicting_snapshots(snapshots, 1000);
    TEST_ASSERT_EQUAL_INT(SAFETY_SCAN_CLEAR,
        request_safety_scan(&area_sim));

    area_sim.flights_runtime[0].status.landed = 1;
    area_sim.flights_runtime[1].status.landed = 1;
    area_sim.simulation_aborted = 0;

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE,
        finalize_parent_threads(&area_sim, report_path));

    f = fopen(report_path, "r");
    TEST_ASSERT_NOT_NULL(f);
    n = fread(buf, 1, sizeof(buf) - 1, f);
    buf[n] = '\0';
    fclose(f);

    TEST_ASSERT_NOT_NULL(strstr(buf, "Total safety violations: 1"));
    TEST_ASSERT_NOT_NULL(strstr(buf, "SAFETY VIOLATION DETECTED"));
    TEST_ASSERT_NULL(strstr(buf, "ABORTED"));

    remove(report_path);
    destroy_parent_thread_state(&area_sim);
    free(area_sim.flights_runtime);
}


void test_final_report_generated_after_abort(void) {
    const char *report_path = "/tmp/us107_abort_test.txt";
   
    area_simulation_t     area_sim;
    simulation_snapshot_t snapshots[2];
    char  buf[4096];
    FILE *f;
    size_t n;

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE,
        setup_thread_test(&area_sim, snapshots, 1));

    set_conflicting_snapshots(snapshots, 2000);

    int scan_result = request_safety_scan(&area_sim);
    TEST_ASSERT_EQUAL_INT(SAFETY_SCAN_ABORT, scan_result);


    area_sim.simulation_aborted = 1;

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE,
        finalize_parent_threads(&area_sim, report_path));

    f = fopen(report_path, "r");
    TEST_ASSERT_NOT_NULL(f);
    n = fread(buf, 1, sizeof(buf) - 1, f);
    buf[n] = '\0';
    fclose(f);

    TEST_ASSERT_NOT_NULL(strstr(buf, "ABORTED"));
    TEST_ASSERT_NOT_NULL(strstr(buf, "Total safety violations: 1"));

    remove(report_path);
    destroy_parent_thread_state(&area_sim);
    free(area_sim.flights_runtime);
}

void test_pending_events_fully_drained_on_abort_finalization(void) {
   
    const size_t N = 3;
    const char  *report_path = "/tmp/us107_drain_test.txt";
    area_simulation_t     area_sim;
    simulation_snapshot_t snapshots[2];

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE,
        setup_thread_test(&area_sim, snapshots, 10));

    for (size_t i = 0; i < N; i++) {
        area_sim.flights_runtime[0].status.landed = 0;
        area_sim.flights_runtime[1].status.landed = 0;
        set_conflicting_snapshots(snapshots, (time_t)(3000 + i));
        TEST_ASSERT_EQUAL_INT(SAFETY_SCAN_CLEAR,
            request_safety_scan(&area_sim));
    }

    area_sim.simulation_aborted = 1;

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE,
        finalize_parent_threads(&area_sim, report_path));

    TEST_ASSERT_EQUAL_UINT(0, area_sim.violation_manager.pending_count);
    TEST_ASSERT_EQUAL_UINT(N, area_sim.violation_manager.current_count);

    remove(report_path);
    destroy_parent_thread_state(&area_sim);
    free(area_sim.flights_runtime);
}

void test_repeated_cond_signals_do_not_lose_events(void) {
    const size_t N = 5;
    const char  *report_path = "/tmp/us107_rapid_signal_test.txt";
    area_simulation_t     area_sim;
    simulation_snapshot_t snapshots[2];

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE,
        setup_thread_test(&area_sim, snapshots, 20));

    for (size_t i = 0; i < N; i++) {
        area_sim.flights_runtime[0].status.landed = 0;
        area_sim.flights_runtime[1].status.landed = 0;
        set_conflicting_snapshots(snapshots, (time_t)(4000 + i));
    
        TEST_ASSERT_EQUAL_INT(SAFETY_SCAN_CLEAR,
            request_safety_scan(&area_sim));
    }

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE,
        finalize_parent_threads(&area_sim, report_path));

    TEST_ASSERT_EQUAL_UINT(N, area_sim.violation_manager.current_count);
    TEST_ASSERT_EQUAL_UINT(N, area_sim.violation_manager.total_violations);

    remove(report_path);
    destroy_parent_thread_state(&area_sim);
    free(area_sim.flights_runtime);
}

void test_report_thread_shuts_down_cleanly_while_waiting_with_no_events(void) {
    const char *report_path = "/tmp/us107_clean_shutdown_test.txt";
    area_simulation_t     area_sim;
    simulation_snapshot_t snapshots[2];
    struct stat           st;

    remove(report_path);

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE,
        setup_thread_test(&area_sim, snapshots, 10));

    
    struct timespec wait = { .tv_sec = 0, .tv_nsec = 30000000L }; 
    nanosleep(&wait, NULL);

    
    stop_parent_threads(&area_sim);

    TEST_ASSERT_FALSE(area_sim.report_thread_started);
    TEST_ASSERT_FALSE(area_sim.safety_thread_started);


    TEST_ASSERT_EQUAL_INT(-1, stat(report_path, &st));

    destroy_parent_thread_state(&area_sim);
    free(area_sim.flights_runtime);
}


int main(void) {
    UNITY_BEGIN();

    RUN_TEST(test_parent_starts_two_dedicated_threads);
    RUN_TEST(test_safety_thread_scans_shared_snapshots_and_report_thread_records_event);
    RUN_TEST(test_safety_thread_does_not_report_separated_flights);
    RUN_TEST(test_safety_thread_requests_abort_at_critical_threshold);
    RUN_TEST(test_report_thread_generates_final_report_after_draining_events);
    RUN_TEST(test_multiple_queued_violations_processed_in_fifo_order);
    RUN_TEST(test_no_report_file_created_before_finalization);
    RUN_TEST(test_final_report_generated_after_normal_simulation);
    RUN_TEST(test_final_report_generated_after_abort);
    RUN_TEST(test_pending_events_fully_drained_on_abort_finalization);
    RUN_TEST(test_repeated_cond_signals_do_not_lose_events);
    RUN_TEST(test_report_thread_shuts_down_cleanly_while_waiting_with_no_events);

    return UNITY_END();
}
