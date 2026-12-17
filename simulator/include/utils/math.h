#ifndef MATH_H
#define MATH_H

#include "../core/flight.h"


float knots_to_meters_per_second(float knots);

//https://stackoverflow.com/questions/5989191/compare-two-floats
int are_floats_equal(float a, float b, float epsilon);

double calculate_horizontal_distance(position_t p1, position_t p2);

double calculate_predicted_latitude(double curr_latitude, double speed, double time);
double calculate_predicted_longitude(double curr_latitude,double curr_longitude, double speed, double time);
double calculate_predicted_altitude(double curr_altitude, double speed, double time);

void calculate_predicted_position(position_t* curr_position,speed_vector_t* curr_speed, double time,position_t* predicted_dist);
#endif