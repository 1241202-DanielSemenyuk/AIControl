#include <math.h>
#include "../include/utils/math.h"
#include "../include/utils/constants.h"

float knots_to_meters_per_second(float knots) {
    return knots * KNOTS_TO_METERS_PER_SECOND;
}


int are_floats_equal(float a, float b, float epsilon) {
    return fabs(a - b) <= epsilon;
}

double calculate_horizontal_distance(position_t p1, position_t p2) {
    double delta_lat = (p1.lat - p2.lat) * GEO_LATITUDE_TO_METERS;
    double delta_lon = (p1.lon - p2.lon) * GEO_LATITUDE_TO_METERS * cos(p1.lat * GEO_DEG_TO_RAD);
    return sqrt(delta_lat * delta_lat + delta_lon * delta_lon);
}

double calculate_predicted_latitude(double curr_latitude, double speed, double time){
    return curr_latitude + (speed * time) / GEO_LATITUDE_TO_METERS;
}

double calculate_predicted_longitude(double curr_latitude,double curr_longitude, double speed, double time){
    return curr_longitude + (speed*time) / (GEO_LATITUDE_TO_METERS * cos(GEO_DEG_TO_RAD * curr_latitude));
}   

double calculate_predicted_altitude(double curr_altitude, double speed, double time){
    return curr_altitude + (speed * time);
}

void calculate_predicted_position(position_t* curr_position,speed_vector_t* curr_speed, double time,position_t* predicted_dist){

    predicted_dist->alt = calculate_predicted_altitude(curr_position->alt,curr_speed->vz,time);
    predicted_dist->lat = calculate_predicted_latitude(curr_position->lat,curr_speed->vy,time);
    predicted_dist->lon = calculate_predicted_longitude(curr_position->lat,curr_position->lon,curr_speed->vx,time);
}