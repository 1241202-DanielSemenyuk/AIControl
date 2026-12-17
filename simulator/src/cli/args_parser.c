#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "../include/cli/args_parser.h"
#include "../include/utils/constants.h"
#include "../include/utils/helpers.h"
#include "../include/core/area.h"

int parse_args(int argc, char* argv[], cli_args_t* args) {
    if (!args) return FAIL_CODE;

    
    if (argc < 6) {
        printf("Usage: %s LAT1 LON1 LAT2 LON2 [OPTIONS] FILE1.json...\n", argv[0]);
        return FAIL_CODE;
    }

    //Sets the defaults
    init_default_config(&args->config);
    args->num_files = 0;
    args->report_output_path = NULL;

    float lat1, lat2, lon1, lon2;
    
    if (read_float(argv[1], "[ERROR] Invalid LAT1", &lat1) != SUCCESS_CODE ||
    read_float(argv[2], "[ERROR] Invalid LON1", &lon1) != SUCCESS_CODE ||
    read_float(argv[3], "[ERROR] Invalid LAT2", &lat2) != SUCCESS_CODE ||
    read_float(argv[4], "[ERROR] Invalid LON2", &lon2) != SUCCESS_CODE) {
        return FAIL_CODE;
    }
    
    args->config.area = create_area(lat1, lat2, lon1, lon2, args->config.area.altitude);

    //Analyze the rest of options
    for(int i = 5; i < argc;i++){
        
        if(strcmp(argv[i], ALTITUDE_FLAG) == 0){
            if (i + 1 >= argc) {
                printf("[ERROR] --altitude requires a value\n");
                return FAIL_CODE;
            }
            
            if (read_float(argv[++i], "[ERROR] Invalid altitude", &args->config.area.altitude) != SUCCESS_CODE) {
                return FAIL_CODE;
            }
            

        } else if (strcmp(argv[i], HSECURITY_FLAG) == 0) {
            if (i + 1 >= argc) {
                printf("[ERROR] --hsecurity requires a value\n");
                return FAIL_CODE;
            }

            if (read_float(argv[++i], "[ERROR] Invalid hsecurity", &args->config.safety_thresholds.horizontal_safe_distance) != SUCCESS_CODE) {
                return FAIL_CODE;
            }
            
        } else if (strcmp(argv[i], VSECURITY_FLAG) == 0) {
            if (i + 1 >= argc) {
                printf("[ERROR] --vsecurity requires a value\n");
                return FAIL_CODE;
            }

            if (read_float(argv[++i], "[ERROR] Invalid vsecurity", &args->config.safety_thresholds.vertical_safe_distance) != SUCCESS_CODE) {
                return FAIL_CODE;
            }

        } else if (strcmp(argv[i], TIMESTEP_FLAG) == 0) {
            if (i + 1 >= argc) {
                printf("[ERROR] --timestep requires a value\n");
                return FAIL_CODE;
            }

            char* endptr;
            args->config.timing.time_step_seconds = (size_t)strtoul(argv[++i], &endptr, 10);
            if (*endptr != '\0') {
                printf("[ERROR] Invalid timestep\n");
                return FAIL_CODE;
            }

        } else if (strcmp(argv[i], CRITICAL_THRESHOLD_FLAG) == 0) {
            if (i + 1 >= argc) {
                printf("[ERROR] --critical-threshold requires a value\n");
                return FAIL_CODE;
            }

            char* endptr;
            long val = strtol(argv[++i], &endptr, 10);
            if (*endptr != '\0' || val <= 0) {
                printf("[ERROR] Invalid critical threshold\n");
                return FAIL_CODE;
            }
            args->config.safety_thresholds.critical_threshold = (int)val;

        } else if (strcmp(argv[i], OUTPUT_SHORT_FLAG) == 0 || strcmp(argv[i], OUTPUT_FLAG) == 0) {
            if (i + 1 >= argc) {
                printf("[ERROR] -o/--output requires a value\n");
                return FAIL_CODE;
            }
            args->report_output_path = argv[++i];

        } else {
            
            if (args->num_files >= MAX_JSON_FILES) {
                printf("[ERROR] Too many JSON files (max %d)\n", MAX_JSON_FILES);
                return FAIL_CODE;
            }
            args->json_files[args->num_files++] = argv[i];
        }
    }
    
    
    if (args->num_files == 0) {
        printf("[ERROR] At least one JSON flight-plan file is required.\n");
        return FAIL_CODE;
    }

    return SUCCESS_CODE;
}
