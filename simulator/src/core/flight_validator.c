
#include <stdio.h>
#include <string.h>

#include "../include/core/flight.h"
#include "../include/utils/constants.h"
#include "../include/io/flight_parser.h"
#include "../include/utils/math.h"

#include <math.h>

int create_flight_from_JSON(flight_t* flight, const char* json_file){
    parse_flight_file(json_file, flight);
    
    return validate_flight(flight);
}

int check_segment_connectivity(const segment_t* prev_seg, const segment_t* next_seg){
    
    float epilson = 0.001f;
    if(are_floats_equal(prev_seg->end_pos.lat, next_seg->start_pos.lat, epilson) && 
        are_floats_equal(prev_seg->end_pos.lon, next_seg->start_pos.lon, epilson) &&
        are_floats_equal(prev_seg->end_pos.alt, next_seg->start_pos.alt, epilson)){
        return SUCCESS_CODE;
    }
    return FAIL_CODE;
}

// Comprehensive validation of a flight plan: checks connectivity, bounds, and string integrity
int validate_flight(const flight_t* flight) {
    if (!flight) return FAIL_CODE;

    if (flight->departure_time == (time_t)-1) {
       printf("[ERROR] Flight %s has empty or missing DepartureTime.\n", flight->designator);
        return FAIL_CODE;
    }

    if (strlen(flight->designator) == 0) {
       printf("[ERROR] Flight has empty designator.\n");
        return FAIL_CODE;
    }
    if (strlen(flight->flight_type) == 0) {
       printf("[ERROR] Flight %s has empty Type.\n", flight->designator);
        return FAIL_CODE;
    }
    if (strlen(flight->route_code) == 0) {
       printf("[ERROR] Flight %s has empty Route.\n", flight->designator);
        return FAIL_CODE;
    }
    if (strlen(flight->departure_airport) == 0 || strlen(flight->destination_airport) == 0) {
       printf("[ERROR] Flight %s has empty airport codes.\n", flight->designator);
        return FAIL_CODE;
    }

    if (flight->initial_fuel < 0.0f) {
       printf("[ERROR] Flight %s has negative fuel: %.1f\n", flight->designator, flight->initial_fuel);
        return FAIL_CODE;
    }

    for (int mode = 0; mode < NUM_FLIGHT_SEGMENTS; mode++) {
        const segment_t* seg = &flight->segments[mode];
        
        if (seg->start_pos.lat < MIN_LAT || seg->start_pos.lat > MAX_LAT ||
            seg->start_pos.lon < MIN_LON || seg->start_pos.lon > MAX_LON ||
            seg->end_pos.lat < MIN_LAT || seg->end_pos.lat > MAX_LAT ||
            seg->end_pos.lon < MIN_LON || seg->end_pos.lon > MAX_LON) {
           printf("[ERROR] Flight %s has invalid coordinates in segment %d.\n", flight->designator, mode);
            return FAIL_CODE;
        }

        for (int i = 0; i < seg->num_profiles; i++) {
            const flight_profile_t* prof = &seg->profiles[i];

            if (prof->altitude < 0.0f) {
               printf("[ERROR] Flight %s has negative altitude %.1f in segment %d profile %d.\n", 
                        flight->designator, prof->altitude, mode, i);
                return FAIL_CODE;
            }

            if (prof->speed.vx < 0.0f) {
               printf("[ERROR] Flight %s has negative horizontal speed %.1f in segment %d profile %d.\n", 
                        flight->designator, prof->speed.vx, mode, i);
                return FAIL_CODE;
            }

            if(prof->speed.vy < 0.0f){
                printf("[ERROR] Flight %s has negative vertical speed %.1f in segment %d profile %d.\n",
                    flight->designator, prof->speed.vy, mode, i);
                return FAIL_CODE;
            }
        }
    }

    const segment_t* ascend = &flight->segments[FLIGHT_MODE_ASCEND];
    const segment_t* cruise = &flight->segments[FLIGHT_MODE_CRUISE];
    const segment_t* descend = &flight->segments[FLIGHT_MODE_DESCEND];

    if(check_segment_connectivity(ascend, cruise) != SUCCESS_CODE){
        printf("[ERROR] Flight %s: Disconnection between Ascend and Cruise segments.\n", flight->designator);
        return FAIL_CODE;
    }
    if(check_segment_connectivity(cruise, descend) != SUCCESS_CODE){
        printf("[ERROR] Flight %s: Disconnection between Cruise and Descend segments.\n", flight->designator);
        return FAIL_CODE;
    }

    return SUCCESS_CODE;
}

