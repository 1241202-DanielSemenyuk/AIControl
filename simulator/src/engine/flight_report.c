#include "engine/flight_report.h"


simulation_snapshot_t* get_last_snapshot(flight_report_t* report){
    if (!report || !report->snapshots || report->count == 0) {
        return NULL;
    }
    return &report->snapshots[report->count - 1];
}
