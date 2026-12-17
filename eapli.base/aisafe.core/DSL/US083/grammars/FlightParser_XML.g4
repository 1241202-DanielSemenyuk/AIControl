parser grammar FlightParser_XML;

options {tokenVocab = FlightLexer;}

// start
prog: flight EOF;

flight: OPEN_FLIGHT
		id
		type
		route
		legs
	   CLOSE_FLIGHT;

id: OPEN_FLIGHT_DESIGNATOR FLIGHT_DESIGNATOR CLOSE_FLIGHT_DESIGNATOR;

type: OPEN_TYPE FLIGHT_TYPE CLOSE_TYPE;

route: OPEN_ROUTE
		route_code
		departure
		arrival
	  CLOSE_ROUTE;

route_code: OPEN_ROUTE_CODE (ROUTE_CODE | FLIGHT_DESIGNATOR) CLOSE_ROUTE_CODE;

departure: OPEN_DEPARTURE
			airport
			time
		  CLOSE_DEPARTURE;

arrival: OPEN_ARRIVAL
		  airport
		  time
		CLOSE_ARRIVAL;

airport: OPEN_AIRPORT AIRPORT_CODE CLOSE_AIRPORT;

time: OPEN_TIME
	   date
	   timezone
	   timezone_offset
	 CLOSE_TIME;

date: OPEN_DATE DATETIME CLOSE_DATE;

timezone: OPEN_TIMEZONE TIMEZONE CLOSE_TIMEZONE;

timezone_offset: OPEN_TIMEZONE_OFFSET TIMEZONE_OFFSET CLOSE_TIMEZONE_OFFSET;

legs: OPEN_LEGS leg+ CLOSE_LEGS;

leg: OPEN_LEG
	  departure
	  arrival
	  fuel
	  flight_profile?
	  segments
	CLOSE_LEG;

fuel: OPEN_FUEL
	   quantity
	   unit
	 CLOSE_FUEL;

quantity: OPEN_QUANTITY NUMBER CLOSE_QUANTITY;

unit: OPEN_UNIT UNIT CLOSE_UNIT;

flight_profile: OPEN_FLIGHT_PROFILE
				climb
				descend
				cruise
			  CLOSE_FLIGHT_PROFILE;

climb: OPEN_CLIMB flight_climb+ CLOSE_CLIMB;

descend: OPEN_DESCEND flight_descend+ CLOSE_DESCEND;

cruise: OPEN_CRUISE flight_speed CLOSE_CRUISE;

flight_climb: profile_point_climb;

flight_descend: profile_point_descend;

profile_point_climb: OPEN_POINT
					profile_point_common_prefix
					climb_rate
				  CLOSE_POINT;

profile_point_descend: OPEN_POINT
					  profile_point_common_prefix
					  descend_rate
				    CLOSE_POINT;

profile_point_common_prefix:
					flight_altitude
					width
					flight_speed;

flight_altitude: OPEN_ALTITUDE value_unit CLOSE_ALTITUDE;

width: OPEN_WIDTH NUMBER CLOSE_WIDTH;

flight_speed: OPEN_SPEED value_unit CLOSE_SPEED;

climb_rate: OPEN_RATE_CLIMB value_unit CLOSE_RATE_CLIMB;

descend_rate: OPEN_RATE_DESCENT value_unit CLOSE_RATE_DESCENT;

value_unit: OPEN_VALUE
			 NUMBER
		   CLOSE_VALUE
		   OPEN_UNIT
				 UNIT
		   CLOSE_UNIT;

segments: OPEN_SEGMENTS segment+ CLOSE_SEGMENTS;

segment: OPEN_SEGMENT
		  segment_mode
		  start
		  end
		CLOSE_SEGMENT;

segment_mode: OPEN_MODE FLIGHT_MODE CLOSE_MODE;

start: OPEN_START
		latitude
		longitude
		segment_altitude
	  CLOSE_START;

end: OPEN_END
	  latitude
	  longitude
	  segment_altitude
	CLOSE_END;

latitude: OPEN_LATITUDE NUMBER CLOSE_LATITUDE;

longitude: OPEN_LONGITUDE NUMBER CLOSE_LONGITUDE;

segment_altitude: OPEN_ALTITUDE quantity_unit CLOSE_ALTITUDE;

quantity_unit: OPEN_QUANTITY
			   NUMBER
			 CLOSE_QUANTITY
			 OPEN_UNIT
						   UNIT
			 CLOSE_UNIT;
