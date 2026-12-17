#ifndef HELPERS_H
#define HELPERS_H

#include <sys/types.h>
#include <unistd.h>


int kill_children(pid_t* pids, size_t n_pids);

int read_float(const char* input, const char* error_msg, float* target);


#endif 