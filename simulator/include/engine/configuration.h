
#ifndef SIMULATOR_CONFIGURATION_H
#define SIMULATOR_CONFIGURATION_H

#include <stddef.h>
#include <time.h>
#include "../core/safety_thresholds.h"
#include "../core/area.h"


// Timing parameters (start, end, and step size) for the simulation
typedef struct {
    time_t start_time;
    time_t end_time;
    size_t time_step_seconds;
} simulation_time_config_t;



// Global configuration settings including safety limits and geographical area
typedef struct {
    safety_thresholds_t safety_thresholds;
    simulation_time_config_t timing;
    area_t area;
} configuration_t;


// Initializes a configuration structure with default pre-defined values
void init_default_config(configuration_t* config);


// Validates that all configuration parameters are within acceptable bounds
int validate_configuration(const configuration_t* config);

#endif 
