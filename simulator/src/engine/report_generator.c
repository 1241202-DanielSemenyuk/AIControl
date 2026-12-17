
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>

#include "../include/engine/report_generator.h"
#include "../include/utils/constants.h"

#define SEPARATOR "===============================================================================\n"
#define THIN_SEP "-------------------------------------------------------------------------------\n"

void write_header(FILE *f) {
    
    time_t now = time(NULL);
    struct tm *tm_info = localtime(&now);
    char time_buf[64];
    strftime(time_buf, sizeof(time_buf), "%Y-%m-%d %H:%M:%S", tm_info);

    fprintf(f, SEPARATOR);
    fprintf(f, "                     SIMULATION REPORT (%s)\n", time_buf);
    fprintf(f, SEPARATOR);
}


void write_summary(FILE *f, const area_simulation_t *area_sim) {
    fprintf(f, "Simulation area: Lat [%.4f, %.4f] Lon [%.4f, %.4f]\n",
            area_sim->config.area.min_lat, area_sim->config.area.max_lat,
            area_sim->config.area.min_lon, area_sim->config.area.max_lon);
    fprintf(f, "Total number of flights: %zu\n", area_sim->n_simulations);
    fprintf(f, "Total safety violations: %zu\n", area_sim->violation_manager.total_violations);

    if (area_sim->simulation_aborted) {
        fprintf(f, "Simulation was ABORTED due to critical safety threshold being exceeded.\n");
    } else {
        fprintf(f, "Simulation completed normally.\n");
    }
    fprintf(f, "\n");

    int all_landed = 1;
    for (size_t i = 0; i < area_sim->n_simulations; i++) {
        if (!area_sim->flights_runtime[i].status.landed) {
            all_landed = 0;
            break;
        }
    }

    fprintf(f, THIN_SEP);
    fprintf(f, "  FINAL VALIDATION RESULT\n");
    fprintf(f, THIN_SEP);

    if (area_sim->violation_manager.total_violations == 0 && all_landed && !area_sim->simulation_aborted) {
        fprintf(f, "Result: PASS\n");
        fprintf(f, "[CONTROLLER] All flights have landed safely. Ending simulation.\n");
    } else {
        fprintf(f, "Result: FAIL\n");
        if (area_sim->violation_manager.total_violations > 0) {
            fprintf(f, "Reason: %zu safety violation(s) detected.\n",
                    area_sim->violation_manager.total_violations);
        }
        if (area_sim->simulation_aborted) {
            fprintf(f, "[CRITICAL!] Simulation safety limit exceeded! Aborting simulation...\n");
        }
        if (!all_landed) {
            fprintf(f, "Reason: Not all flights landed successfully.\n");
        }
    }
    fprintf(f, "\n");
}

void write_flight_statuses(FILE *f, const area_simulation_t *area_sim) {
    fprintf(f, THIN_SEP);
    fprintf(f, "  INDIVIDUAL FLIGHT EXECUTION STATUSES\n");
    fprintf(f, THIN_SEP);

    for (size_t i = 0; i < area_sim->n_simulations; i++) {
        flight_exit_status_t *s = &area_sim->flights_runtime[i].status;
        fprintf(f, "Flight #%zu [%s]:\n", i + 1, area_sim->flights_runtime[i].designator);

        if (s->safety_violation) {
            fprintf(f, "  Status: SAFETY VIOLATION DETECTED\n");
        } else if (s->landed) {
            fprintf(f, "  Status: LANDED\n");
        } else if (area_sim->simulation_aborted) {
            fprintf(f, "  Status: SIMULATION ABORTED (Critical Safety Limit Exceeded)\n");
        } else {
            fprintf(f, "  Status: DID NOT LAND\n");
        }

        if (s->exited_normally) {
            fprintf(f, "  [CONTROLLER] Process terminated normally with value %d.\n", s->exit_code);
        } else if (s->terminated_by_signal) {
            fprintf(f, "  [CONTROLLER] Process was terminated by signal %d.\n", s->signal_number);
        } else {
            fprintf(f, "  Exit info: Unknown (process may not have been waited on)\n");
        }

        if (area_sim->flights_runtime && area_sim->flights_runtime[i].report.count > 0) {
            simulation_snapshot_t *last = &area_sim->flights_runtime[i].report.snapshots[area_sim->flights_runtime[i].report.count - 1];
            fprintf(f, "  Last known position: Lat=%.4f, Lon=%.4f, Alt=%.2fm\n",
                    last->current_position.lat, last->current_position.lon, last->current_position.alt);
            fprintf(f, "  Last known speed:    Vx=%.2f, Vy=%.2f, Vz=%.2f\n",
                    last->current_speed.vx, last->current_speed.vy, last->current_speed.vz);
            fprintf(f, "  Total snapshots recorded: %zu\n", area_sim->flights_runtime[i].report.count);
        }
        fprintf(f, "\n");
    }
}

void write_violations(FILE *f, const area_simulation_t *area_sim) {
    fprintf(f, THIN_SEP);
    fprintf(f, "  SAFETY VIOLATION EVENTS\n");
    fprintf(f, THIN_SEP);

    if (area_sim->violation_manager.current_count == 0) {
        fprintf(f, "No safety violations were detected during the simulation.\n\n");
        return;
    }

    for (size_t i = 0; i < area_sim->violation_manager.current_count; i++) {
        const violations_t *v = &area_sim->violation_manager.violations_array[i];

        struct tm *tm_info = localtime(&v->timestamp);
        char time_buf[64];
        strftime(time_buf, sizeof(time_buf), "%Y-%m-%d %H:%M:%S", tm_info);

        fprintf(f, "Violation #%zu:\n", i + 1);
        fprintf(f, "  [VIOLATION] Collision risk between %s and %s in instant %ld!\n",
                area_sim->flights_runtime[v->flight_i].designator,
                area_sim->flights_runtime[v->flight_j].designator,
                v->timestamp);
        fprintf(f, "  Timestamp: %s (epoch: %ld)\n", time_buf, v->timestamp);
        fprintf(f, "  %s -> Position: Lat=%.4f, Lon=%.4f, Alt=%.2fm\n",
                area_sim->flights_runtime[v->flight_i].designator,
                v->snapshot_a.current_position.lat,
                v->snapshot_a.current_position.lon,
                v->snapshot_a.current_position.alt);
        fprintf(f, "  %s -> Speed:    Vx=%.2f, Vy=%.2f, Vz=%.2f\n",
                area_sim->flights_runtime[v->flight_i].designator,
                v->snapshot_a.current_speed.vx,
                v->snapshot_a.current_speed.vy,
                v->snapshot_a.current_speed.vz);
        fprintf(f, "  %s -> Position: Lat=%.4f, Lon=%.4f, Alt=%.2fm\n",
                area_sim->flights_runtime[v->flight_j].designator,
                v->snapshot_b.current_position.lat,
                v->snapshot_b.current_position.lon,
                v->snapshot_b.current_position.alt);
        fprintf(f, "  %s -> Speed:    Vx=%.2f, Vy=%.2f, Vz=%.2f\n",
                area_sim->flights_runtime[v->flight_j].designator,
                v->snapshot_b.current_speed.vx,
                v->snapshot_b.current_speed.vy,
                v->snapshot_b.current_speed.vz);
        fprintf(f, "\n");
    }
}

void write_flight_trajectory(FILE *f, const area_simulation_t *area_sim) {
    fprintf(f, THIN_SEP);
    fprintf(f, "  FLIGHT TRAJECTORY\n");
    fprintf(f, THIN_SEP);

    for (size_t i = 0; i < area_sim->n_simulations; i++) {
        if (!area_sim->flights_runtime || area_sim->flights_runtime[i].report.count == 0) continue;

        fprintf(f, "Flight [%s] - %zu snapshots:\n",
                area_sim->flights_runtime[i].designator,
                area_sim->flights_runtime[i].report.count);

        for (size_t j = 0; j < area_sim->flights_runtime[i].report.count; j++) {
            simulation_snapshot_t *snap = &area_sim->flights_runtime[i].report.snapshots[j];

            struct tm *tm_info = localtime(&snap->current_time);
            char time_buf[16];
            strftime(time_buf, sizeof(time_buf), "%H:%M", tm_info);

            fprintf(f, "  [RADAR] Flight %s -> Lat: %.4f, Lon: %.4f, Alt: %.2fm (t=%ld) @ %s\n",
                    area_sim->flights_runtime[i].designator,
                    snap->current_position.lat, snap->current_position.lon, snap->current_position.alt,
                    snap->current_time, time_buf);
        }
        fprintf(f, "\n");
    }
}

int generate_simulation_report(const area_simulation_t *area_sim, const char *filename) {
    if (!area_sim || !filename) return FAIL_CODE;

    FILE *f = fopen(filename, "w");
    if (!f) {
        perror("[REPORT] Failed to open report file for writing");
        return FAIL_CODE;
    }

    write_header(f);
    write_summary(f, area_sim);
    write_flight_statuses(f, area_sim);
    write_violations(f, area_sim);
    write_flight_trajectory(f, area_sim);

    fprintf(f, SEPARATOR);
    fprintf(f, "                     END OF REPORT\n");
    fprintf(f, SEPARATOR);

    fclose(f);

    printf("[REPORT] Simulation report saved to: %s\n", filename);
    return SUCCESS_CODE;
}
