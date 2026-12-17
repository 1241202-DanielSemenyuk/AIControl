
#ifndef SIMULATOR_AREA_H
#define SIMULATOR_AREA_H


// Geographical boundaries and target altitude for the simulation area
typedef struct {
    float min_lat;
    float max_lat;
    float min_lon;
    float max_lon;
    float altitude;
} area_t;


// Checks if the area coordinates are within global limits and valid
int validate_area(const area_t* area);
//Creates an area with the given coordinates and altitude
area_t create_area(float lat1, float lat2, float lon1, float lon2, float altitude);

#endif 