
#ifndef SIMULATOR_SAFETY_THRESHOLDS_H
#define SIMULATOR_SAFETY_THRESHOLDS_H


// Minimal safe distances (horizontal and vertical) between simulated flights
typedef struct {
    float horizontal_safe_distance;
    float vertical_safe_distance;
    size_t critical_threshold;
} safety_thresholds_t;

#endif 
