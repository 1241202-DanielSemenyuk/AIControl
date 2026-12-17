// Generated from /Users/daniel/Documents/GitHub/sem4pi2526-sem4pi2526_2dj1/eapli.base/aisafe.core/DSL/US083/grammars/FlightParser_JSON.g4 by ANTLR 4.13.1
package output;
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link FlightParser_JSON}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface FlightParser_JSONVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#prog}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProg(FlightParser_JSON.ProgContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#flight}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFlight(FlightParser_JSON.FlightContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#id}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitId(FlightParser_JSON.IdContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#type}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitType(FlightParser_JSON.TypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#flight_type}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFlight_type(FlightParser_JSON.Flight_typeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#route}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRoute(FlightParser_JSON.RouteContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#route_code}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRoute_code(FlightParser_JSON.Route_codeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#route_departure}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRoute_departure(FlightParser_JSON.Route_departureContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#route_departure_time}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRoute_departure_time(FlightParser_JSON.Route_departure_timeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#route_arrival}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRoute_arrival(FlightParser_JSON.Route_arrivalContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#route_arrival_time}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRoute_arrival_time(FlightParser_JSON.Route_arrival_timeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#leg_list}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLeg_list(FlightParser_JSON.Leg_listContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#leg}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLeg(FlightParser_JSON.LegContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#leg_departure}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLeg_departure(FlightParser_JSON.Leg_departureContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#leg_departure_time}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLeg_departure_time(FlightParser_JSON.Leg_departure_timeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#leg_arrival}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLeg_arrival(FlightParser_JSON.Leg_arrivalContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#leg_arrival_time}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLeg_arrival_time(FlightParser_JSON.Leg_arrival_timeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#fuel_needed}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFuel_needed(FlightParser_JSON.Fuel_neededContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#flight_profile}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFlight_profile(FlightParser_JSON.Flight_profileContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#climb_section}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClimb_section(FlightParser_JSON.Climb_sectionContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#climb}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClimb(FlightParser_JSON.ClimbContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#profile_point_climb}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProfile_point_climb(FlightParser_JSON.Profile_point_climbContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#descend_section}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDescend_section(FlightParser_JSON.Descend_sectionContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#descend}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDescend(FlightParser_JSON.DescendContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#profile_point_descend}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProfile_point_descend(FlightParser_JSON.Profile_point_descendContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#profile_point_common_prefix}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProfile_point_common_prefix(FlightParser_JSON.Profile_point_common_prefixContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#width}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWidth(FlightParser_JSON.WidthContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#cruise_section}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCruise_section(FlightParser_JSON.Cruise_sectionContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#segments}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSegments(FlightParser_JSON.SegmentsContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#segment}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSegment(FlightParser_JSON.SegmentContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#flight_mode}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFlight_mode(FlightParser_JSON.Flight_modeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#start_node}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStart_node(FlightParser_JSON.Start_nodeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#end_node}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEnd_node(FlightParser_JSON.End_nodeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#coordinates_block}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCoordinates_block(FlightParser_JSON.Coordinates_blockContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#latitude}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLatitude(FlightParser_JSON.LatitudeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#longitude}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLongitude(FlightParser_JSON.LongitudeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#profile_value_unit_block}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProfile_value_unit_block(FlightParser_JSON.Profile_value_unit_blockContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#profile_altitude_block}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProfile_altitude_block(FlightParser_JSON.Profile_altitude_blockContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#profile_speed_block}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProfile_speed_block(FlightParser_JSON.Profile_speed_blockContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#profile_rate_climb_block}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProfile_rate_climb_block(FlightParser_JSON.Profile_rate_climb_blockContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#profile_rate_descend_block}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProfile_rate_descend_block(FlightParser_JSON.Profile_rate_descend_blockContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_JSON#segment_altitude_block}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSegment_altitude_block(FlightParser_JSON.Segment_altitude_blockContext ctx);
}