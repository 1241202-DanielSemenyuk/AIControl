parser grammar FlightParser_JSON;

options {tokenVocab = FlightLexer;}

//start
prog: flight+ EOF;

//flight
flight: LEFT_BRACE
        id
        type
        route
        leg_list
      RIGHT_BRACE;

id: FLIGHT_DESIGNATOR_KEY COLON (FLIGHT_DESIGNATOR | QUOTE FLIGHT_DESIGNATOR QUOTE) (COMMA|SEMI_COLON)?;

type: TYPE_KEY COLON flight_type (COMMA|SEMI_COLON)?;

flight_type: FLIGHT_TYPE | QUOTE FLIGHT_TYPE QUOTE;

route: ROUTE_KEY COLON LEFT_BRACE
        route_code COMMA
        route_departure COMMA
        route_arrival
      RIGHT_BRACE (COMMA|SEMI_COLON)?;

 route_code: ROUTE_CODE_KEY COLON (ROUTE_CODE | FLIGHT_DESIGNATOR | QUOTE ROUTE_CODE QUOTE | QUOTE FLIGHT_DESIGNATOR QUOTE) (COMMA|SEMI_COLON)?;

route_departure: DEPARTURE_KEY COLON LEFT_BRACE
                    AIRPORT_KEY COLON (AIRPORT_CODE | QUOTE AIRPORT_CODE QUOTE) COMMA
                    route_departure_time
                RIGHT_BRACE (COMMA|SEMI_COLON)?;

route_departure_time: TIME_KEY COLON LEFT_BRACE
                    DATE_KEY COLON DATETIME COMMA
                    TIMEZONE_KEY COLON (TIMEZONE | QUOTE TIMEZONE QUOTE) COMMA
                    TIMEZONE_OFFSET_KEY COLON (TIMEZONE_OFFSET | QUOTE TIMEZONE_OFFSET QUOTE)
                 RIGHT_BRACE;

route_arrival: ARRIVAL_KEY COLON LEFT_BRACE
                  AIRPORT_KEY COLON (AIRPORT_CODE | QUOTE AIRPORT_CODE QUOTE) COMMA
                  route_arrival_time
               RIGHT_BRACE (COMMA|SEMI_COLON)?;

route_arrival_time: TIME_KEY COLON LEFT_BRACE
                    DATE_KEY COLON DATETIME COMMA
                    TIMEZONE_KEY COLON (TIMEZONE | QUOTE TIMEZONE QUOTE) COMMA
                    TIMEZONE_OFFSET_KEY COLON (TIMEZONE_OFFSET | QUOTE TIMEZONE_OFFSET QUOTE)
                 RIGHT_BRACE;

leg_list: LEG_KEY COLON LEFT_BRACKET leg (COMMA leg)* RIGHT_BRACKET;

leg: LEFT_BRACE
        leg_departure COMMA
        leg_arrival COMMA
        fuel_needed
        (COMMA flight_profile)?
        COMMA segments
      RIGHT_BRACE;

leg_departure: DEPARTURE_KEY COLON LEFT_BRACE
                    AIRPORT_KEY COLON (AIRPORT_CODE | QUOTE AIRPORT_CODE QUOTE) COMMA
                    leg_departure_time
                 RIGHT_BRACE (COMMA|SEMI_COLON)?;

leg_departure_time: TIME_KEY COLON LEFT_BRACE
                    DATE_KEY COLON DATETIME COMMA
                    TIMEZONE_KEY COLON (TIMEZONE | QUOTE TIMEZONE QUOTE) COMMA
                    TIMEZONE_OFFSET_KEY COLON (TIMEZONE_OFFSET | QUOTE TIMEZONE_OFFSET QUOTE)
                 RIGHT_BRACE;

leg_arrival: ARRIVAL_KEY COLON LEFT_BRACE
                  AIRPORT_KEY COLON (AIRPORT_CODE | QUOTE AIRPORT_CODE QUOTE) COMMA
                  leg_arrival_time
               RIGHT_BRACE (COMMA|SEMI_COLON)?;

leg_arrival_time: TIME_KEY COLON LEFT_BRACE
                    DATE_KEY COLON DATETIME COMMA
                    TIMEZONE_KEY COLON (TIMEZONE | QUOTE TIMEZONE QUOTE) COMMA
                    TIMEZONE_OFFSET_KEY COLON (TIMEZONE_OFFSET | QUOTE TIMEZONE_OFFSET QUOTE)
                 RIGHT_BRACE;

fuel_needed: FUEL_KEY COLON LEFT_BRACE
        QUANTITY_KEY COLON NUMBER COMMA
        UNIT_KEY COLON (UNIT | QUOTE UNIT QUOTE)
        RIGHT_BRACE (COMMA|SEMI_COLON)?;

flight_profile: FLIGHT_PROFILE_KEY COLON LEFT_BRACE
        climb_section COMMA
        descend_section COMMA
        cruise_section RIGHT_BRACE (COMMA|SEMI_COLON)?;

//Subida
climb_section: CLIMB_KEY COLON LEFT_BRACKET
            climb (COMMA climb)*
        RIGHT_BRACKET;

climb: profile_point_climb;

profile_point_climb:
      LEFT_BRACE
        profile_point_common_prefix
        profile_rate_climb_block
      RIGHT_BRACE;

//Descida
descend_section: DESCEND_KEY COLON LEFT_BRACKET
            descend (COMMA descend)*
        RIGHT_BRACKET;

descend: profile_point_descend;

profile_point_descend:
      LEFT_BRACE
        profile_point_common_prefix
        profile_rate_descend_block
      RIGHT_BRACE;

profile_point_common_prefix:
      profile_altitude_block COMMA
      width COMMA
      profile_speed_block COMMA;

width: WIDTH_KEY COLON NUMBER;

cruise_section: CRUISE_KEY COLON LEFT_BRACE
        profile_speed_block
      RIGHT_BRACE;

segments:
    SEGMENTS_KEY COLON LEFT_BRACKET
        segment (COMMA segment)*
    RIGHT_BRACKET (COMMA | SEMI_COLON)? ;

segment:
    LEFT_BRACE
        flight_mode COMMA
        start_node COMMA
        end_node
    RIGHT_BRACE ;

flight_mode: MODE_KEY COLON (FLIGHT_MODE | QUOTE FLIGHT_MODE QUOTE) ;

start_node: START_KEY COLON coordinates_block ;
end_node: END_KEY COLON coordinates_block ;

coordinates_block:
    LEFT_BRACE
        latitude COMMA
        longitude COMMA
        segment_altitude_block
    RIGHT_BRACE ;

latitude: LATITUDE_KEY COLON NUMBER ;
longitude: LONGITUDE_KEY COLON NUMBER ;

profile_value_unit_block:
    LEFT_BRACE
        VALUE_KEY COLON NUMBER COMMA
        UNIT_KEY COLON (UNIT | QUOTE UNIT QUOTE)
    RIGHT_BRACE ;

profile_altitude_block: ALTITUDE_KEY COLON profile_value_unit_block ;
profile_speed_block: SPEED_KEY COLON profile_value_unit_block ;
profile_rate_climb_block: RATE_CLIMB_KEY COLON profile_value_unit_block ;
profile_rate_descend_block: RATE_DESCENT_KEY COLON profile_value_unit_block ;

segment_altitude_block:
    ALTITUDE_KEY COLON LEFT_BRACE
        QUANTITY_KEY COLON NUMBER COMMA
        UNIT_KEY COLON (UNIT | QUOTE UNIT QUOTE)
     RIGHT_BRACE ;
