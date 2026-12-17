
#include <stdio.h>
#include <stdlib.h>

#include "../include/cli/args_parser.h"
#include "../include/io/flight_parser.h"
#include "../include/utils/constants.h"
#include "../include/engine/area_simulation_controller.h"

// Entry point: orchestrates configuration validation, parsing, and simulation start
int main(int argc, char* argv[]) {

    
    //Parse arguments then validate configuration
    cli_args_t args;
    if (parse_args(argc, argv, &args) != SUCCESS_CODE) {
        return EXIT_FAILURE;
    }

    if (validate_configuration(&args.config) != SUCCESS_CODE) {
        return EXIT_FAILURE;
    }

    //Parse flight plans from JSON files and validate them
    flight_t* flights = (flight_t*)calloc((size_t)args.num_files, sizeof(flight_t));
    if (!flights) {
       printf("[ERROR] Memory allocation failed for flights.\n");
        return EXIT_FAILURE;
    }
    
    for (int i = 0; i < args.num_files; i++) {
        if (create_flight_from_JSON(&flights[i], args.json_files[i]) != SUCCESS_CODE) {
           printf("[ERROR] Creation of flight from flight file %s failed.\n", args.json_files[i]);
            free(flights);
            return EXIT_FAILURE;
        }
    }

    printf("[INFO] All configurations and flight plans are valid. Ready to simulate.\n");

    run_area_simulation(&args.config, flights, args.num_files, args.report_output_path);

    return EXIT_SUCCESS;
}
