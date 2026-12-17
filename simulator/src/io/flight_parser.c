
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "../include/io/flight_parser.h"
#include "../include/utils/constants.h"
#include "../include/utils/math.h"
#include "../include/cJSON/cJSON.h"



static char* read_file_to_string(const char* filepath) {
    FILE* file = fopen(filepath, "rb");
    if (!file) {
        fprintf(stderr, "[ERROR] Cannot open file: %s\n", filepath);
        return NULL;
    }

    fseek(file, 0, SEEK_END);
    long length = ftell(file);
    fseek(file, 0, SEEK_SET);

    if (length <= 0) {
        fprintf(stderr, "[ERROR] File is empty or unreadable: %s\n", filepath);
        fclose(file);
        return NULL;
    }

    char* buffer = (char*)malloc((size_t)length + 1);
    if (!buffer) {
        fprintf(stderr, "[ERROR] Memory allocation failed for file: %s\n", filepath);
        fclose(file);
        return NULL;
    }

    size_t read_count = fread(buffer, 1, (size_t)length, file);
    fclose(file);

    if ((long)read_count != length) {
        fprintf(stderr, "[ERROR] Failed to read complete file: %s\n", filepath);
        free(buffer);
        return NULL;
    }

    buffer[length] = '\0';
    return buffer;
}


static float json_get_float(const cJSON* obj, const char* key, float default_val) {
    const cJSON* item = cJSON_GetObjectItemCaseSensitive(obj, key);
    if (cJSON_IsNumber(item)) {
        return (float)item->valuedouble;
    }
    return default_val;
}


static void json_get_string(const cJSON* obj, const char* key, char* dest, size_t dest_size) {
    const cJSON* item = cJSON_GetObjectItemCaseSensitive(obj, key);
    if (cJSON_IsString(item) && item->valuestring != NULL) {
        strncpy(dest, item->valuestring, dest_size - 1);
        dest[dest_size - 1] = '\0';
    } else {
        dest[0] = '\0';
    }
}


static int parse_profile_array(const cJSON* array, segment_t* segment, int is_climb) {
    if (!cJSON_IsArray(array)) return FAIL_CODE;

    int count = cJSON_GetArraySize(array);
    if (count > MAX_PROFILES_PER_SEGMENT) {
        count = MAX_PROFILES_PER_SEGMENT;
    }

    segment->num_profiles = count;
    segment->current_profile_index = 0;

    for (int i = 0; i < count; i++) {
        const cJSON* entry = cJSON_GetArrayItem(array, i);
        if (!cJSON_IsObject(entry)) continue;

        const cJSON* alt_obj   = cJSON_GetObjectItemCaseSensitive(entry, "Altitude");
        const cJSON* speed_obj = cJSON_GetObjectItemCaseSensitive(entry, "Speed");

        /* Support both:
         *   old format: "Altitude": 0          (bare number)
         *   v1c format: "Altitude": {"Value": 0, "Unit": "m"}  (object)
         */
        if (cJSON_IsObject(alt_obj)) {
            segment->profiles[i].altitude = json_get_float(alt_obj, "Value", 0.0f);
        } else if (cJSON_IsNumber(alt_obj)) {
            segment->profiles[i].altitude = (float)alt_obj->valuedouble;
        } else {
            segment->profiles[i].altitude = 0.0f;
        }

        float speed_knots = json_get_float(speed_obj, "Value", 0.0f);
        segment->profiles[i].speed.vx = knots_to_meters_per_second(speed_knots);
        segment->profiles[i].speed.vy = 0.0f;

        if (is_climb) {
            const cJSON* rate_obj = cJSON_GetObjectItemCaseSensitive(entry, "RateClimb");
            segment->profiles[i].speed.vz = json_get_float(rate_obj, "Value", 0.0f);
        } else {
            const cJSON* rate_obj = cJSON_GetObjectItemCaseSensitive(entry, "RateDescent");
            segment->profiles[i].speed.vz = json_get_float(rate_obj, "Value", 0.0f);
        }
    }

    return SUCCESS_CODE;
}


static int parse_cruise(const cJSON* cruise_obj, segment_t* segment) {
    if (!cJSON_IsObject(cruise_obj)) return FAIL_CODE;

    segment->num_profiles = 1;
    segment->current_profile_index = 0;

    const cJSON* speed_obj = cJSON_GetObjectItemCaseSensitive(cruise_obj, "Speed");
    float speed_knots = json_get_float(speed_obj, "Value", 0.0f);

    segment->profiles[0].speed.vx = knots_to_meters_per_second(speed_knots);
    segment->profiles[0].speed.vy = 0.0f;
    segment->profiles[0].speed.vz = 0.0f;
    segment->profiles[0].altitude = 0.0f; 

    return SUCCESS_CODE;
}



static int parse_segments(const cJSON* segments_array, flight_t* flight) {
    if (!cJSON_IsArray(segments_array)) return FAIL_CODE;

    int count = cJSON_GetArraySize(segments_array);
    if (count == 0) return FAIL_CODE;

    for (int i = 0; i < count; i++) {
        const cJSON* seg_json = cJSON_GetArrayItem(segments_array, i);
        const cJSON* mode_json = cJSON_GetObjectItemCaseSensitive(seg_json, "Mode");
        
        flight_mode_e mode;
        if (!cJSON_IsString(mode_json)) continue;
        
        if (strcmp(mode_json->valuestring, "climb") == 0) mode = FLIGHT_MODE_ASCEND;
        else if (strcmp(mode_json->valuestring, "cruise") == 0) mode = FLIGHT_MODE_CRUISE;
        else if (strcmp(mode_json->valuestring, "descend") == 0) mode = FLIGHT_MODE_DESCEND;
        else continue;

        const cJSON* start = cJSON_GetObjectItemCaseSensitive(seg_json, "Start");
        const cJSON* end   = cJSON_GetObjectItemCaseSensitive(seg_json, "End");

        if (cJSON_IsObject(start)) {
            flight->segments[mode].start_pos.lat = json_get_float(start, "Latitude", 0.0f);
            flight->segments[mode].start_pos.lon = json_get_float(start, "Longitude", 0.0f);
            const cJSON* alt_obj = cJSON_GetObjectItemCaseSensitive(start, "Altitude");
            flight->segments[mode].start_pos.alt = json_get_float(alt_obj, "Quantity", 0.0f);
            
            
            if (i == 0) {
                flight->current_position = flight->segments[mode].start_pos;
            }
        }

        if (cJSON_IsObject(end)) {
            flight->segments[mode].end_pos.lat = json_get_float(end, "Latitude", 0.0f);
            flight->segments[mode].end_pos.lon = json_get_float(end, "Longitude", 0.0f);
            const cJSON* alt_obj = cJSON_GetObjectItemCaseSensitive(end, "Altitude");
            flight->segments[mode].end_pos.alt = json_get_float(alt_obj, "Quantity", 0.0f);
        }

        
        if (mode == FLIGHT_MODE_CRUISE) {
            flight->segments[FLIGHT_MODE_CRUISE].profiles[0].altitude = flight->segments[mode].start_pos.alt;
        }
    }

    return SUCCESS_CODE;
}


int parse_flight_file(const char* filepath, flight_t* flight) {
    if (!filepath || !flight) return FAIL_CODE;

    
    memset(flight, 0, sizeof(flight_t));
    flight->departure_time = (time_t)-1; 

    char* json_str = read_file_to_string(filepath);
    if (!json_str) return FAIL_CODE;

    cJSON* root = cJSON_Parse(json_str);
    free(json_str);

    if (!root) {
        fprintf(stderr, "[ERROR] JSON parse error in %s: %s\n",
                filepath, cJSON_GetErrorPtr() ? cJSON_GetErrorPtr() : "unknown");
        return FAIL_CODE;
    }

    
    json_get_string(root, "Type",  flight->flight_type,  DEFAULT_STRING_LENGTH);
    json_get_string(root, "Route", flight->route_code,   ROUTE_CODE_LENGTH);

    
    const cJSON* id_item = cJSON_GetObjectItemCaseSensitive(root, "ID");
    if (cJSON_IsNumber(id_item)) {
        snprintf(flight->designator, FLIGHT_DESIGNATOR_MAX_LENGTH, "%d", id_item->valueint);
    }

    
    const cJSON* dep_time_item = cJSON_GetObjectItemCaseSensitive(root, "DepartureTime");
    if (cJSON_IsString(dep_time_item) && dep_time_item->valuestring) {
        int hours = 0, minutes = 0;
        if (sscanf(dep_time_item->valuestring, "%d:%d", &hours, &minutes) == 2) {
            flight->departure_time = (time_t)(hours * 3600 + minutes * 60);
        }
    }

    
    const cJSON* leg_array = cJSON_GetObjectItemCaseSensitive(root, "Leg");
    if (!cJSON_IsArray(leg_array) || cJSON_GetArraySize(leg_array) == 0) {
        fprintf(stderr, "[ERROR] No 'Leg' array found in %s\n", filepath);
        cJSON_Delete(root);
        return FAIL_CODE;
    }

    const cJSON* leg = cJSON_GetArrayItem(leg_array, 0);

    
    json_get_string(leg, "Departure", flight->departure_airport,   AIRPORT_CODE_LENGTH);
    json_get_string(leg, "Arrival",   flight->destination_airport, AIRPORT_CODE_LENGTH);

    
    const cJSON* fuel_obj = cJSON_GetObjectItemCaseSensitive(leg, "Fuel");
    flight->initial_fuel = json_get_float(fuel_obj, "Quantity", 0.0f);

    
    const cJSON* profile = cJSON_GetObjectItemCaseSensitive(leg, "Flight Profile");
    if (!cJSON_IsObject(profile)) {
        fprintf(stderr, "[ERROR] No 'Flight Profile' found in leg of %s\n", filepath);
        cJSON_Delete(root);
        return FAIL_CODE;
    }

    
    const cJSON* climb_array = cJSON_GetObjectItemCaseSensitive(profile, "Climb");
    if (parse_profile_array(climb_array, &flight->segments[FLIGHT_MODE_ASCEND], 1) != SUCCESS_CODE) {
        fprintf(stderr, "[WARN] Failed to parse Climb profiles in %s\n", filepath);
    }

    
    const cJSON* descend_array = cJSON_GetObjectItemCaseSensitive(profile, "Descend");
    if (parse_profile_array(descend_array, &flight->segments[FLIGHT_MODE_DESCEND], 0) != SUCCESS_CODE) {
        fprintf(stderr, "[WARN] Failed to parse Descend profiles in %s\n", filepath);
    }

    
    const cJSON* cruise_obj = cJSON_GetObjectItemCaseSensitive(profile, "Cruise");
    if (parse_cruise(cruise_obj, &flight->segments[FLIGHT_MODE_CRUISE]) != SUCCESS_CODE) {
        fprintf(stderr, "[WARN] Failed to parse Cruise profile in %s\n", filepath);
    }

    
    const cJSON* segments_array = cJSON_GetObjectItemCaseSensitive(leg, "Segments");
    if (parse_segments(segments_array, flight) != SUCCESS_CODE) {
        fprintf(stderr, "[ERROR] Failed to parse Segments or disconnected segments detected in %s\n", filepath);
        cJSON_Delete(root);
        return FAIL_CODE;
    }

    
    flight->current_mode   = FLIGHT_MODE_ASCEND;
    flight->current_status = FLIGHT_STATUS_WAITING;
    flight->current_speed  = flight->segments[FLIGHT_MODE_ASCEND].profiles[0].speed;

    cJSON_Delete(root);
    return SUCCESS_CODE;
}

int parse_flight_files(const char** filepaths, int count, flight_t* flights) {
    if (!filepaths || !flights || count <= 0) return FAIL_CODE;

    for (int i = 0; i < count; i++) {
        if (parse_flight_file(filepaths[i], &flights[i]) != SUCCESS_CODE) {
            fprintf(stderr, "[ERROR] Failed to parse flight file [%d]: %s\n", i, filepaths[i]);
            return FAIL_CODE;
        }
    }

    return SUCCESS_CODE;
}
