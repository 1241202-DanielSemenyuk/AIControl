#define _POSIX_C_SOURCE 200809L
#include <signal.h>
#include <stdlib.h>
#include <stdio.h>
#include "../include/utils/helpers.h"
#include "../include/utils/constants.h"

int kill_children(pid_t* pids, size_t n_pids) {
    for(size_t i = 0; i < n_pids; i++) {
        
        if(pids[i] > 0) {
            if(kill(pids[i], SIGTERM) == -1) {
                printf("[ERROR] Failed to kill process.");
                
            }
        }
    }
    return SUCCESS_CODE;
}


//strof reference https://www.geeksforgeeks.org/c/strtof-function-c/

int read_float(const char* input, const char* error_msg, float* target) {
    char* endptr = NULL;
    *target = strtof(input, &endptr);
    if (*endptr != '\0') {
        printf("%s",error_msg);
        *target = 0;
        return FAIL_CODE;
    }
    return SUCCESS_CODE;
}