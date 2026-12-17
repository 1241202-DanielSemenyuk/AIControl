
#include <stddef.h>
#include <math.h>
#include "../include/core/area.h"
#include "../include/utils/constants.h"

int validate_area(const area_t* area) {
    if (area == NULL) {
        return FAIL_CODE;
    }

    if (area->min_lat > area->max_lat || area->min_lon > area->max_lon) {
        return FAIL_CODE;
    }

    if (area->min_lat < MIN_LAT || area->max_lat > MAX_LAT || area->min_lon < MIN_LON || area->max_lon > MAX_LON || area->altitude < MIN_ALT) {
        return FAIL_CODE;
    }

    return SUCCESS_CODE;
}


//fminf https://www.educative.io/answers/what-is-fminf-in-c
area_t create_area(float lat1, float lat2, float lon1, float lon2, float altitude) {
    area_t area;

    area.min_lat = fminf(lat1, lat2); //returns the minimum value of two floats
    area.max_lat = fmaxf(lat1, lat2); //returns the maximum value of two floats

    area.min_lon = fminf(lon1, lon2);
    area.max_lon = fmaxf(lon1, lon2);

    area.altitude = altitude;
    
    return area;
}