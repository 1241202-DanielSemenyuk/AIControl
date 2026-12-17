// Generated from /Users/daniel/Documents/GitHub/sem4pi2526-sem4pi2526_2dj1/eapli.base/aisafe.core/DSL/US083/grammars/FlightParser_JSON.g4 by ANTLR 4.13.1
package output;
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link FlightParser_JSON}.
 */
public interface FlightParser_JSONListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#prog}.
	 * @param ctx the parse tree
	 */
	void enterProg(FlightParser_JSON.ProgContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#prog}.
	 * @param ctx the parse tree
	 */
	void exitProg(FlightParser_JSON.ProgContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#flight}.
	 * @param ctx the parse tree
	 */
	void enterFlight(FlightParser_JSON.FlightContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#flight}.
	 * @param ctx the parse tree
	 */
	void exitFlight(FlightParser_JSON.FlightContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#id}.
	 * @param ctx the parse tree
	 */
	void enterId(FlightParser_JSON.IdContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#id}.
	 * @param ctx the parse tree
	 */
	void exitId(FlightParser_JSON.IdContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#type}.
	 * @param ctx the parse tree
	 */
	void enterType(FlightParser_JSON.TypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#type}.
	 * @param ctx the parse tree
	 */
	void exitType(FlightParser_JSON.TypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#flight_type}.
	 * @param ctx the parse tree
	 */
	void enterFlight_type(FlightParser_JSON.Flight_typeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#flight_type}.
	 * @param ctx the parse tree
	 */
	void exitFlight_type(FlightParser_JSON.Flight_typeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#route}.
	 * @param ctx the parse tree
	 */
	void enterRoute(FlightParser_JSON.RouteContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#route}.
	 * @param ctx the parse tree
	 */
	void exitRoute(FlightParser_JSON.RouteContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#route_code}.
	 * @param ctx the parse tree
	 */
	void enterRoute_code(FlightParser_JSON.Route_codeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#route_code}.
	 * @param ctx the parse tree
	 */
	void exitRoute_code(FlightParser_JSON.Route_codeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#route_departure}.
	 * @param ctx the parse tree
	 */
	void enterRoute_departure(FlightParser_JSON.Route_departureContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#route_departure}.
	 * @param ctx the parse tree
	 */
	void exitRoute_departure(FlightParser_JSON.Route_departureContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#route_departure_time}.
	 * @param ctx the parse tree
	 */
	void enterRoute_departure_time(FlightParser_JSON.Route_departure_timeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#route_departure_time}.
	 * @param ctx the parse tree
	 */
	void exitRoute_departure_time(FlightParser_JSON.Route_departure_timeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#route_arrival}.
	 * @param ctx the parse tree
	 */
	void enterRoute_arrival(FlightParser_JSON.Route_arrivalContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#route_arrival}.
	 * @param ctx the parse tree
	 */
	void exitRoute_arrival(FlightParser_JSON.Route_arrivalContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#route_arrival_time}.
	 * @param ctx the parse tree
	 */
	void enterRoute_arrival_time(FlightParser_JSON.Route_arrival_timeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#route_arrival_time}.
	 * @param ctx the parse tree
	 */
	void exitRoute_arrival_time(FlightParser_JSON.Route_arrival_timeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#leg_list}.
	 * @param ctx the parse tree
	 */
	void enterLeg_list(FlightParser_JSON.Leg_listContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#leg_list}.
	 * @param ctx the parse tree
	 */
	void exitLeg_list(FlightParser_JSON.Leg_listContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#leg}.
	 * @param ctx the parse tree
	 */
	void enterLeg(FlightParser_JSON.LegContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#leg}.
	 * @param ctx the parse tree
	 */
	void exitLeg(FlightParser_JSON.LegContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#leg_departure}.
	 * @param ctx the parse tree
	 */
	void enterLeg_departure(FlightParser_JSON.Leg_departureContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#leg_departure}.
	 * @param ctx the parse tree
	 */
	void exitLeg_departure(FlightParser_JSON.Leg_departureContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#leg_departure_time}.
	 * @param ctx the parse tree
	 */
	void enterLeg_departure_time(FlightParser_JSON.Leg_departure_timeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#leg_departure_time}.
	 * @param ctx the parse tree
	 */
	void exitLeg_departure_time(FlightParser_JSON.Leg_departure_timeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#leg_arrival}.
	 * @param ctx the parse tree
	 */
	void enterLeg_arrival(FlightParser_JSON.Leg_arrivalContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#leg_arrival}.
	 * @param ctx the parse tree
	 */
	void exitLeg_arrival(FlightParser_JSON.Leg_arrivalContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#leg_arrival_time}.
	 * @param ctx the parse tree
	 */
	void enterLeg_arrival_time(FlightParser_JSON.Leg_arrival_timeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#leg_arrival_time}.
	 * @param ctx the parse tree
	 */
	void exitLeg_arrival_time(FlightParser_JSON.Leg_arrival_timeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#fuel_needed}.
	 * @param ctx the parse tree
	 */
	void enterFuel_needed(FlightParser_JSON.Fuel_neededContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#fuel_needed}.
	 * @param ctx the parse tree
	 */
	void exitFuel_needed(FlightParser_JSON.Fuel_neededContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#flight_profile}.
	 * @param ctx the parse tree
	 */
	void enterFlight_profile(FlightParser_JSON.Flight_profileContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#flight_profile}.
	 * @param ctx the parse tree
	 */
	void exitFlight_profile(FlightParser_JSON.Flight_profileContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#climb_section}.
	 * @param ctx the parse tree
	 */
	void enterClimb_section(FlightParser_JSON.Climb_sectionContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#climb_section}.
	 * @param ctx the parse tree
	 */
	void exitClimb_section(FlightParser_JSON.Climb_sectionContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#climb}.
	 * @param ctx the parse tree
	 */
	void enterClimb(FlightParser_JSON.ClimbContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#climb}.
	 * @param ctx the parse tree
	 */
	void exitClimb(FlightParser_JSON.ClimbContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#profile_point_climb}.
	 * @param ctx the parse tree
	 */
	void enterProfile_point_climb(FlightParser_JSON.Profile_point_climbContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#profile_point_climb}.
	 * @param ctx the parse tree
	 */
	void exitProfile_point_climb(FlightParser_JSON.Profile_point_climbContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#descend_section}.
	 * @param ctx the parse tree
	 */
	void enterDescend_section(FlightParser_JSON.Descend_sectionContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#descend_section}.
	 * @param ctx the parse tree
	 */
	void exitDescend_section(FlightParser_JSON.Descend_sectionContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#descend}.
	 * @param ctx the parse tree
	 */
	void enterDescend(FlightParser_JSON.DescendContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#descend}.
	 * @param ctx the parse tree
	 */
	void exitDescend(FlightParser_JSON.DescendContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#profile_point_descend}.
	 * @param ctx the parse tree
	 */
	void enterProfile_point_descend(FlightParser_JSON.Profile_point_descendContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#profile_point_descend}.
	 * @param ctx the parse tree
	 */
	void exitProfile_point_descend(FlightParser_JSON.Profile_point_descendContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#profile_point_common_prefix}.
	 * @param ctx the parse tree
	 */
	void enterProfile_point_common_prefix(FlightParser_JSON.Profile_point_common_prefixContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#profile_point_common_prefix}.
	 * @param ctx the parse tree
	 */
	void exitProfile_point_common_prefix(FlightParser_JSON.Profile_point_common_prefixContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#width}.
	 * @param ctx the parse tree
	 */
	void enterWidth(FlightParser_JSON.WidthContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#width}.
	 * @param ctx the parse tree
	 */
	void exitWidth(FlightParser_JSON.WidthContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#cruise_section}.
	 * @param ctx the parse tree
	 */
	void enterCruise_section(FlightParser_JSON.Cruise_sectionContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#cruise_section}.
	 * @param ctx the parse tree
	 */
	void exitCruise_section(FlightParser_JSON.Cruise_sectionContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#segments}.
	 * @param ctx the parse tree
	 */
	void enterSegments(FlightParser_JSON.SegmentsContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#segments}.
	 * @param ctx the parse tree
	 */
	void exitSegments(FlightParser_JSON.SegmentsContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#segment}.
	 * @param ctx the parse tree
	 */
	void enterSegment(FlightParser_JSON.SegmentContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#segment}.
	 * @param ctx the parse tree
	 */
	void exitSegment(FlightParser_JSON.SegmentContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#flight_mode}.
	 * @param ctx the parse tree
	 */
	void enterFlight_mode(FlightParser_JSON.Flight_modeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#flight_mode}.
	 * @param ctx the parse tree
	 */
	void exitFlight_mode(FlightParser_JSON.Flight_modeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#start_node}.
	 * @param ctx the parse tree
	 */
	void enterStart_node(FlightParser_JSON.Start_nodeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#start_node}.
	 * @param ctx the parse tree
	 */
	void exitStart_node(FlightParser_JSON.Start_nodeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#end_node}.
	 * @param ctx the parse tree
	 */
	void enterEnd_node(FlightParser_JSON.End_nodeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#end_node}.
	 * @param ctx the parse tree
	 */
	void exitEnd_node(FlightParser_JSON.End_nodeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#coordinates_block}.
	 * @param ctx the parse tree
	 */
	void enterCoordinates_block(FlightParser_JSON.Coordinates_blockContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#coordinates_block}.
	 * @param ctx the parse tree
	 */
	void exitCoordinates_block(FlightParser_JSON.Coordinates_blockContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#latitude}.
	 * @param ctx the parse tree
	 */
	void enterLatitude(FlightParser_JSON.LatitudeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#latitude}.
	 * @param ctx the parse tree
	 */
	void exitLatitude(FlightParser_JSON.LatitudeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#longitude}.
	 * @param ctx the parse tree
	 */
	void enterLongitude(FlightParser_JSON.LongitudeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#longitude}.
	 * @param ctx the parse tree
	 */
	void exitLongitude(FlightParser_JSON.LongitudeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#profile_value_unit_block}.
	 * @param ctx the parse tree
	 */
	void enterProfile_value_unit_block(FlightParser_JSON.Profile_value_unit_blockContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#profile_value_unit_block}.
	 * @param ctx the parse tree
	 */
	void exitProfile_value_unit_block(FlightParser_JSON.Profile_value_unit_blockContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#profile_altitude_block}.
	 * @param ctx the parse tree
	 */
	void enterProfile_altitude_block(FlightParser_JSON.Profile_altitude_blockContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#profile_altitude_block}.
	 * @param ctx the parse tree
	 */
	void exitProfile_altitude_block(FlightParser_JSON.Profile_altitude_blockContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#profile_speed_block}.
	 * @param ctx the parse tree
	 */
	void enterProfile_speed_block(FlightParser_JSON.Profile_speed_blockContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#profile_speed_block}.
	 * @param ctx the parse tree
	 */
	void exitProfile_speed_block(FlightParser_JSON.Profile_speed_blockContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#profile_rate_climb_block}.
	 * @param ctx the parse tree
	 */
	void enterProfile_rate_climb_block(FlightParser_JSON.Profile_rate_climb_blockContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#profile_rate_climb_block}.
	 * @param ctx the parse tree
	 */
	void exitProfile_rate_climb_block(FlightParser_JSON.Profile_rate_climb_blockContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#profile_rate_descend_block}.
	 * @param ctx the parse tree
	 */
	void enterProfile_rate_descend_block(FlightParser_JSON.Profile_rate_descend_blockContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#profile_rate_descend_block}.
	 * @param ctx the parse tree
	 */
	void exitProfile_rate_descend_block(FlightParser_JSON.Profile_rate_descend_blockContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_JSON#segment_altitude_block}.
	 * @param ctx the parse tree
	 */
	void enterSegment_altitude_block(FlightParser_JSON.Segment_altitude_blockContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_JSON#segment_altitude_block}.
	 * @param ctx the parse tree
	 */
	void exitSegment_altitude_block(FlightParser_JSON.Segment_altitude_blockContext ctx);
}