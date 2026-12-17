
#ifndef ARGS_PARSER_H
#define ARGS_PARSER_H

#include "../engine/configuration.h"


#define MAX_JSON_FILES 128


// Container for all command-line inputs and configuration flags
typedef struct {
    configuration_t config;
    const char* json_files[MAX_JSON_FILES];
    int num_files;
    const char* report_output_path;
} cli_args_t;


// Parses argc/argv and populates the cli_args_t structure
int parse_args(int argc, char* argv[], cli_args_t* args);

#endif 
