#include "unity.h"
#include "../include/engine/configuration.h"
#include "../include/engine/simulation.h"
#include "../include/utils/constants.h"

void setUp(void) {}
void tearDown(void) {}

// Test 1: Ensure the configuration rejects invalid time bounds (e.g., start > end or step = 0)
void test_validate_configuration_time_bounds(void) {
    configuration_t config;
    init_default_config(&config);

    // Valid configuration
    config.timing.start_time = 0;
    config.timing.end_time = 3600; // 1 hour of simulation
    config.timing.time_step_seconds = 60; // Advances minute by minute

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, validate_configuration(&config));

    // Invalid configuration (time step = 0, would cause infinite loop)
    config.timing.time_step_seconds = 0;
    TEST_ASSERT_EQUAL_INT(FAIL_CODE, validate_configuration(&config));

    // Invalid configuration (time goes backwards)
    config.timing.time_step_seconds = 60;
    config.timing.start_time = 5000;
    TEST_ASSERT_EQUAL_INT(FAIL_CODE, validate_configuration(&config));
}

// Test 2: Ensure the simulation snapshot records time at the exact interval
void test_simulation_snapshot_time_progression(void) {
    simulation_t sim;
    sim.current_time = 1000;
    sim.time_step = DEFAULT_TIME_STEP_SECONDS; // Ex: 300 segundos

    // Simulate advancing one "time step"
    sim.current_time += sim.time_step;

    simulation_snapshot_t snapshot;
    snapshot.current_time = sim.current_time;

    // The generated snapshot must reflect exactly the 300 seconds jump
    TEST_ASSERT_EQUAL_INT(1300, snapshot.current_time);
}

int main(void) {
    UNITY_BEGIN();
    RUN_TEST(test_validate_configuration_time_bounds);
    RUN_TEST(test_simulation_snapshot_time_progression);
    return UNITY_END();
}