#include "unity.h"
#include "../include/core/flight.h"
#include "../include/utils/constants.h"
#include <string.h>

void setUp(void) {
    
}

void tearDown(void) {
    
}

/**
 * Test: Valid flight should return SUCCESS_CODE
 */
void test_validate_flight_valid(void) {
    
    flight_t flight;
    memset(&flight, 0, sizeof(flight_t));
    strcpy(flight.designator, "TP123");
    strcpy(flight.flight_type, "regular");
    strcpy(flight.route_code, "AA123");
    strcpy(flight.departure_airport, "OPO");
    strcpy(flight.destination_airport, "MAD");
    flight.departure_time = 32400; 
    flight.initial_fuel = 4000.0f;

    
    for(int i=0; i<3; i++) {
        flight.segments[i].start_pos.lat = 40.0f;
        flight.segments[i].start_pos.lon = -8.0f;
        flight.segments[i].start_pos.alt = 0.0f;
        flight.segments[i].end_pos.lat = 40.0f;
        flight.segments[i].end_pos.lon = -8.0f;
        flight.segments[i].end_pos.alt = 0.0f;
    }

    
    int result = validate_flight(&flight);

    
    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);
}

/**
 * Test: Negative altitude should fail
 */
void test_validate_flight_negative_altitude(void) {
    
    flight_t flight;
    memset(&flight, 0, sizeof(flight_t));
    strcpy(flight.designator, "ERR1");
    flight.departure_time = 100;
    strcpy(flight.flight_type, "test");
    strcpy(flight.route_code, "R1");
    strcpy(flight.departure_airport, "A");
    strcpy(flight.destination_airport, "B");
    
    
    flight.segments[FLIGHT_MODE_ASCEND].num_profiles = 1;
    flight.segments[FLIGHT_MODE_ASCEND].profiles[0].altitude = -10.0f;

    
    int result = validate_flight(&flight);

    
    TEST_ASSERT_EQUAL_INT(FAIL_CODE, result);
}

/**
 * Test: Disconnected segments should fail
 */
void test_validate_flight_disconnected_segments(void) {
    
    flight_t flight;
    memset(&flight, 0, sizeof(flight_t));
    strcpy(flight.designator, "ERR2");
    flight.departure_time = 100;
    strcpy(flight.flight_type, "test");
    strcpy(flight.route_code, "R1");
    strcpy(flight.departure_airport, "A");
    strcpy(flight.destination_airport, "B");

    
    flight.segments[FLIGHT_MODE_ASCEND].end_pos.lat = 40.0f;
    flight.segments[FLIGHT_MODE_ASCEND].end_pos.lon = -8.0f;
    flight.segments[FLIGHT_MODE_ASCEND].end_pos.alt = 5000.0f;

    
    flight.segments[FLIGHT_MODE_CRUISE].start_pos.lat = 41.0f;
    flight.segments[FLIGHT_MODE_CRUISE].start_pos.lon = -9.0f;
    flight.segments[FLIGHT_MODE_CRUISE].start_pos.alt = 5000.0f;

    
    int result = validate_flight(&flight);

    
    TEST_ASSERT_EQUAL_INT(FAIL_CODE, result);
}

/**
 * Test: Boundary coordinates should pass
 */
void test_validate_flight_boundary_coordinates(void) {
    
    flight_t flight;
    memset(&flight, 0, sizeof(flight_t));
    strcpy(flight.designator, "BOUNDS");
    strcpy(flight.flight_type, "regular");
    strcpy(flight.route_code, "AA123");
    strcpy(flight.departure_airport, "OPO");
    strcpy(flight.destination_airport, "MAD");
    flight.departure_time = 0;
    flight.initial_fuel = 100.0f;

    
    flight.segments[FLIGHT_MODE_ASCEND].start_pos.lat = MIN_LAT;
    flight.segments[FLIGHT_MODE_ASCEND].start_pos.lon = MIN_LON;
    flight.segments[FLIGHT_MODE_ASCEND].start_pos.alt = 0.0f;
    flight.segments[FLIGHT_MODE_ASCEND].end_pos.lat = 0.0f;
    flight.segments[FLIGHT_MODE_ASCEND].end_pos.lon = 0.0f;
    flight.segments[FLIGHT_MODE_ASCEND].end_pos.alt = 5000.0f;

    
    flight.segments[FLIGHT_MODE_CRUISE].start_pos.lat = 0.0f;
    flight.segments[FLIGHT_MODE_CRUISE].start_pos.lon = 0.0f;
    flight.segments[FLIGHT_MODE_CRUISE].start_pos.alt = 5000.0f;
    flight.segments[FLIGHT_MODE_CRUISE].end_pos.lat = MAX_LAT;
    flight.segments[FLIGHT_MODE_CRUISE].end_pos.lon = MAX_LON;
    flight.segments[FLIGHT_MODE_CRUISE].end_pos.alt = 5000.0f;

    
    flight.segments[FLIGHT_MODE_DESCEND].start_pos.lat = MAX_LAT;
    flight.segments[FLIGHT_MODE_DESCEND].start_pos.lon = MAX_LON;
    flight.segments[FLIGHT_MODE_DESCEND].start_pos.alt = 5000.0f;
    flight.segments[FLIGHT_MODE_DESCEND].end_pos.lat = MIN_LAT;
    flight.segments[FLIGHT_MODE_DESCEND].end_pos.lon = MIN_LON;
    flight.segments[FLIGHT_MODE_DESCEND].end_pos.alt = 0.0f;

    
    int result = validate_flight(&flight);

    
    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);
}

/**
 * Test: Zero fuel should pass
 */
void test_validate_flight_zero_fuel(void) {
    
    flight_t flight;
    memset(&flight, 0, sizeof(flight_t));
    strcpy(flight.designator, "FUEL0");
    flight.departure_time = 0;
    strcpy(flight.flight_type, "test");
    strcpy(flight.route_code, "R1");
    strcpy(flight.departure_airport, "A");
    strcpy(flight.destination_airport, "B");
    flight.initial_fuel = 0.0f;

    
    int result = validate_flight(&flight);

    
    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);
}

int main(void) {
    UNITY_BEGIN();
    RUN_TEST(test_validate_flight_valid);
    RUN_TEST(test_validate_flight_negative_altitude);
    RUN_TEST(test_validate_flight_disconnected_segments);
    RUN_TEST(test_validate_flight_boundary_coordinates);
    RUN_TEST(test_validate_flight_zero_fuel);
    return UNITY_END();
}
