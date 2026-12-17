#ifndef REPORT_GENERATOR_H
#define REPORT_GENERATOR_H

#include "area_simulation_controller.h"

#define REPORT_FILENAME "simulation_report.txt"

// Generates the final simulation report and writes it to a file
int generate_simulation_report(const area_simulation_t *area_sim, const char *filename);

#endif
