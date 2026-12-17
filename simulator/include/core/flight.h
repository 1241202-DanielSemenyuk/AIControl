#ifndef FLIGHT_H
#define FLIGHT_H

#include <time.h>
#include "../utils/constants.h"



// 3D coordinates (latitude, longitude, altitude)
typedef struct {
    float lat;
    float lon;
    float alt;
} position_t;

// Speed components in 3 directions
typedef struct {
    float vx;//lon
    float vy;//lat
    float vz;//alt
} speed_vector_t;

// Flight parameters at a specific moment
typedef struct {
    speed_vector_t speed; //climb rate at altitude
    float altitude;
} flight_profile_t;

// Stage of a flight with its waypoints and profiles
typedef struct {
    position_t start_pos;
    position_t end_pos;
    flight_profile_t profiles[MAX_PROFILES_PER_SEGMENT];
    int current_profile_index;
    int num_profiles;
} segment_t;


typedef enum {
    FLIGHT_MODE_ASCEND = 0,
    FLIGHT_MODE_CRUISE = 1,
    FLIGHT_MODE_DESCEND = 2
} flight_mode_e;


typedef enum {
    FLIGHT_STATUS_WAITING = 0,
    FLIGHT_STATUS_IN_AIR = 1,
    FLIGHT_STATUS_VIOLATED_SECURITY = 2
} flight_status_e;



// Full state and identification of a flight
typedef struct {
    time_t departure_time;

    float initial_fuel;
    flight_mode_e current_mode;
    flight_status_e current_status;
    
    position_t current_position;
    speed_vector_t current_speed;
    
    segment_t segments[NUM_FLIGHT_SEGMENTS]; 

    char departure_airport[AIRPORT_CODE_LENGTH];
    char destination_airport[AIRPORT_CODE_LENGTH];
    char route_code[ROUTE_CODE_LENGTH];
    char designator[FLIGHT_DESIGNATOR_MAX_LENGTH];
    char flight_type[DEFAULT_STRING_LENGTH];

} flight_t;

#include "flight_validator.h"

#endif 