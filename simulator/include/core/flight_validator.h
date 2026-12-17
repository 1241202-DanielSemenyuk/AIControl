
#ifndef FLIGHT_VALIDATOR_H
#define FLIGHT_VALIDATOR_H

int validate_flight(const flight_t* flight);

int create_flight_from_JSON(flight_t* flight, const char* json_file);

int check_segment_connectivity(const segment_t* prev_seg, const segment_t* next_seg);

#endif 
