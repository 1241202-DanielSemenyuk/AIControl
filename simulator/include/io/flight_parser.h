
#ifndef FLIGHT_PARSER_H
#define FLIGHT_PARSER_H

#include "../core/flight.h"


int parse_flight_file(const char* filepath, flight_t* flight);


int parse_flight_files(const char** filepaths, int count, flight_t* flights);

#endif 
