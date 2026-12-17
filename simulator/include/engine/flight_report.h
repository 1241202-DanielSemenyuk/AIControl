#ifndef FLIGHT_REPORT_H
#define FLIGHT_REPORT_H

#include "simulation.h"

// Stores the history of snapshots for a single flight
typedef struct {
    simulation_snapshot_t *snapshots;
    size_t count;
} flight_report_t;


simulation_snapshot_t* get_last_snapshot(flight_report_t* report);

#endif
