#include "unity.h"
#include "../include/io/flight_parser.h"
#include "../include/utils/constants.h"
#include <stdio.h>

void setUp(void) {}
void tearDown(void) {}

/**
 * Test: Parsing a valid flight plan
 */
void test_parse_flight_file_valid(void) {
    
    flight_t flight;
    const char* path = "../resources/valid_set/Flight_Plan_v0c.json";

    
    int result = parse_flight_file(path, &flight);

    
    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);
    TEST_ASSERT_EQUAL_STRING("123456", flight.designator);
    TEST_ASSERT_FLOAT_WITHIN(0.001f, 41.262891f, flight.segments[FLIGHT_MODE_ASCEND].start_pos.lat);
    TEST_ASSERT_EQUAL_INT(FLIGHT_MODE_ASCEND, flight.current_mode);
    TEST_ASSERT_EQUAL_INT(FLIGHT_STATUS_WAITING, flight.current_status);
}

void test_parse_flight_file_sets_departure_time(void) {
    flight_t flight;
    const char* path = "../resources/valid_set/Flight_Plan_v0c.json";

    int result = parse_flight_file(path, &flight);

    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);
    TEST_ASSERT_EQUAL_INT(32400, (int)flight.departure_time);
}

/**
 * Test: Parsing a flight plan with negative altitude (should parse, but validate_flight will catch it)
 */
void test_parse_flight_file_negative_altitude(void) {
    
    flight_t flight;
    const char* path = "../resources/invalid_set/negative_altitude.json";

    
    int result = parse_flight_file(path, &flight);

    
    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);
    TEST_ASSERT_EQUAL_INT(FAIL_CODE, validate_flight(&flight));
}

/**
 * Test: Parsing a flight plan with disconnected segments
 * Note: Current parser returns SUCCESS if JSON is valid, but the validator should catch it.
 * Actually, I modified parse_segments to NOT return FAIL_CODE on disconnected segments 
 * to delegate that to the validator as requested ("após isso quero correr os parser, e por fim um 
 * Wait, the user said "depois do parsing quero que cada flight passe por uma função de check".
 */
void test_parse_flight_file_broken_segments(void) {
    
    flight_t flight;
    const char* path = "../resources/invalid_set/broken_segments.json";

    
    int result = parse_flight_file(path, &flight);

    
    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);
    TEST_ASSERT_EQUAL_INT(FAIL_CODE, validate_flight(&flight));
}

/**
 * Test: Parsing a non-existent file
 */
void test_parse_flight_file_not_found(void) {
    
    flight_t flight;
    const char* path = "../resources/non_existent.json";

    
    int result = parse_flight_file(path, &flight);

    
    TEST_ASSERT_EQUAL_INT(FAIL_CODE, result);
}

/**
 * Test: Parsing a flight plan with bad strings (empty Type/Route)
 */
void test_parse_flight_file_bad_strings(void) {
    
    flight_t flight;
    const char* path = "../resources/invalid_set/Flight_Plan_Bad_Strings.json";

    
    int result = parse_flight_file(path, &flight);

    
    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);
    TEST_ASSERT_EQUAL_INT(FAIL_CODE, validate_flight(&flight));
}

/**
 * Test: Parsing a flight plan with bad fuel (negative)
 */
void test_parse_flight_file_bad_fuel(void) {
    
    flight_t flight;
    const char* path = "../resources/invalid_set/Flight_Plan_Bad_Fuel.json";

    
    int result = parse_flight_file(path, &flight);

    
    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);
    TEST_ASSERT_EQUAL_INT(FAIL_CODE, validate_flight(&flight));
}

/**
 * Test: Parsing a flight plan with missing departure time
 */
void test_parse_flight_file_missing_time(void) {
    
    flight_t flight;
    const char* path = "../resources/invalid_set/Flight_Plan_Missing_Time.json";

    
    int result = parse_flight_file(path, &flight);

    
    
    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);
    TEST_ASSERT_EQUAL_INT(FAIL_CODE, validate_flight(&flight));
}

/**
 * Test: Parsing a flight plan with bad altitude (negative in a large file)
 */
void test_parse_flight_file_bad_altitude(void) {
    
    flight_t flight;
    const char* path = "../resources/invalid_set/Flight_Plan_Bad_Altitude.json";

    
    int result = parse_flight_file(path, &flight);

    
    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);
    TEST_ASSERT_EQUAL_INT(FAIL_CODE, validate_flight(&flight));
}

/**
 * Test: Parsing a flight plan with malformed profiles (climb missing altitude)
 */
void test_parse_flight_file_malformed_profile(void) {
    
    flight_t flight;
    const char* path = "../resources/invalid_set/malformed_profile.json";

    
    int result = parse_flight_file(path, &flight);

    
    TEST_ASSERT_EQUAL_INT(SUCCESS_CODE, result);
    
    
    TEST_ASSERT_EQUAL_FLOAT(0.0f, flight.segments[FLIGHT_MODE_ASCEND].profiles[0].altitude);
}

int main(void) {
    UNITY_BEGIN();
    RUN_TEST(test_parse_flight_file_valid);
    RUN_TEST(test_parse_flight_file_sets_departure_time);
    RUN_TEST(test_parse_flight_file_negative_altitude);
    RUN_TEST(test_parse_flight_file_broken_segments);
    RUN_TEST(test_parse_flight_file_not_found);
    RUN_TEST(test_parse_flight_file_bad_strings);
    RUN_TEST(test_parse_flight_file_bad_fuel);
    RUN_TEST(test_parse_flight_file_missing_time);
    RUN_TEST(test_parse_flight_file_bad_altitude);
    RUN_TEST(test_parse_flight_file_malformed_profile);
    return UNITY_END();
}
