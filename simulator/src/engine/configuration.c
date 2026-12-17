
#include <stdio.h>
#include <stddef.h>
#include "../include/engine/configuration.h"
#include "../include/utils/constants.h"


void init_default_config(configuration_t* config) {
    if (config == NULL) return;

    
    config->timing.start_time = 0;
    config->timing.end_time = 10000;
    config->timing.time_step_seconds = DEFAULT_TIME_STEP_SECONDS;

    
    config->safety_thresholds.horizontal_safe_distance = DEFAULT_HORIZONTAL_SAFE_DISTANCE;
    config->safety_thresholds.vertical_safe_distance = DEFAULT_VERTICAL_SAFE_DISTANCE;
    config->safety_thresholds.critical_threshold = DEFAULT_CRITICAL_THRESHOLD;

    //Invalid values to be set
    config->area.min_lat = -1.0f;
    config->area.max_lat = -1.0f;
    config->area.min_lon = -1.0f;
    config->area.max_lon = -1.0f;
    config->area.altitude = DEFAULT_ALTITUDE;
}

int validate_configuration(const configuration_t* config) {
    if (config == NULL) return FAIL_CODE;


    if (config->timing.time_step_seconds <= 0) {
        printf("[ERROR] Invalid time step: %zu seconds. Must be positive.\n", config->timing.time_step_seconds);
        return FAIL_CODE;
    }


    if (config->safety_thresholds.horizontal_safe_distance <= 0) {
        printf("[ERROR] Invalid horizontal safety distance: %.1f. Must be positive.\n", config->safety_thresholds.horizontal_safe_distance);
        return FAIL_CODE;
    }
    if (config->safety_thresholds.vertical_safe_distance <= 0) {
        printf("[ERROR] Invalid vertical safety distance: %.1f. Must be positive.\n", config->safety_thresholds.vertical_safe_distance);
        return FAIL_CODE;
    }
    if (config->safety_thresholds.critical_threshold <= 0) {
        printf("[ERROR] Invalid critical threshold: %ld. Must be positive.\n", config->safety_thresholds.critical_threshold);
        return FAIL_CODE;
    }


    if (validate_area(&config->area) != SUCCESS_CODE) {
        printf("[ERROR] Geographical area validation failed.\n");
        return FAIL_CODE;
    }

    if (config->timing.time_step_seconds == 0) {
            printf("[ERROR] Invalid time step: 0 seconds. Must be positive.\n");
            return FAIL_CODE;
    }

    if (config->timing.start_time > config->timing.end_time) {
            printf("[ERROR] Start time cannot be after end time.\n");
            return FAIL_CODE;
    }

    return SUCCESS_CODE;
}
