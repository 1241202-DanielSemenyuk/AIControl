#include "unity.h"
#include "../include/engine/configuration.h"
#include "../include/utils/constants.h"
#include <string.h>

void setUp(void) {}
void tearDown(void) {}

/**
 * Test: Default configuration should be valid
 */
void test_configuration_default_is_valid(void) {
    
    configuration_t config;

    
    init_default_config(&config);
    
    
    
    
    config.area.min_lat = 40.0f;
    config.area.max_lat = 45.0f;
    config.area.min_lon = -10.0f;
    config.area.max_lon = -5.0f;
    config.area.altitude = 10000.0f;

    
    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, validate_configuration(&config));
}

/**
 * Test: Negative time step should fail
 */
void test_configuration_invalid_timestep(void) {
    
    configuration_t config;
    init_default_config(&config);
    config.timing.time_step_seconds = 0;

    
    TEST_ASSERT_EQUAL_INT(FAIL_CODE, validate_configuration(&config));
}

/**
 * Test: Invalid safety distances should fail
 */
void test_configuration_invalid_safety_distances(void) {
    
    configuration_t config;
    init_default_config(&config);
    
    
    config.safety_thresholds.horizontal_safe_distance = -1.0f;
    
    
    TEST_ASSERT_EQUAL_INT(FAIL_CODE, validate_configuration(&config));

    
    config.safety_thresholds.horizontal_safe_distance = 100.0f;
    config.safety_thresholds.vertical_safe_distance = -5.0f;

    
    TEST_ASSERT_EQUAL_INT(FAIL_CODE, validate_configuration(&config));
}

/**
 * Test: Invalid area coordinates should fail
 */
void test_configuration_invalid_area(void) {
    
    configuration_t config;
    init_default_config(&config);

    
    config.area.min_lat = 50.0f;
    config.area.max_lat = 40.0f;

    
    TEST_ASSERT_EQUAL_INT(FAIL_CODE, validate_configuration(&config));

    
    config.area.min_lat = -100.0f;
    config.area.max_lat = 40.0f;

    
    TEST_ASSERT_EQUAL_INT(FAIL_CODE, validate_configuration(&config));
}

void test_configuration_invalid_critical_threshold(void) {
    configuration_t config;
    init_default_config(&config);
    config.safety_thresholds.critical_threshold = 0;

    TEST_ASSERT_EQUAL_INT(FAIL_CODE, validate_configuration(&config));
}

int main(void) {
    UNITY_BEGIN();
    RUN_TEST(test_configuration_default_is_valid);
    RUN_TEST(test_configuration_invalid_timestep);
    RUN_TEST(test_configuration_invalid_safety_distances);
    RUN_TEST(test_configuration_invalid_area);
    RUN_TEST(test_configuration_invalid_critical_threshold);
    return UNITY_END();
}
