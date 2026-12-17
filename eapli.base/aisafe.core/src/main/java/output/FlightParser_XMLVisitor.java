// Generated from /Users/daniel/Documents/GitHub/sem4pi2526-sem4pi2526_2dj1/eapli.base/aisafe.core/DSL/US083/grammars/FlightParser_XML.g4 by ANTLR 4.13.1
package output;
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link FlightParser_XML}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface FlightParser_XMLVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#prog}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProg(FlightParser_XML.ProgContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#flight}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFlight(FlightParser_XML.FlightContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#id}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitId(FlightParser_XML.IdContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#type}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitType(FlightParser_XML.TypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#route}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRoute(FlightParser_XML.RouteContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#route_code}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRoute_code(FlightParser_XML.Route_codeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#departure}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeparture(FlightParser_XML.DepartureContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#arrival}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArrival(FlightParser_XML.ArrivalContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#airport}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAirport(FlightParser_XML.AirportContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#time}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTime(FlightParser_XML.TimeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#date}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDate(FlightParser_XML.DateContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#timezone}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTimezone(FlightParser_XML.TimezoneContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#timezone_offset}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTimezone_offset(FlightParser_XML.Timezone_offsetContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#legs}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLegs(FlightParser_XML.LegsContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#leg}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLeg(FlightParser_XML.LegContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#fuel}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFuel(FlightParser_XML.FuelContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#quantity}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitQuantity(FlightParser_XML.QuantityContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#unit}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUnit(FlightParser_XML.UnitContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#flight_profile}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFlight_profile(FlightParser_XML.Flight_profileContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#climb}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClimb(FlightParser_XML.ClimbContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#descend}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDescend(FlightParser_XML.DescendContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#cruise}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCruise(FlightParser_XML.CruiseContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#flight_climb}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFlight_climb(FlightParser_XML.Flight_climbContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#flight_descend}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFlight_descend(FlightParser_XML.Flight_descendContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#profile_point_climb}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProfile_point_climb(FlightParser_XML.Profile_point_climbContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#profile_point_descend}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProfile_point_descend(FlightParser_XML.Profile_point_descendContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#profile_point_common_prefix}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProfile_point_common_prefix(FlightParser_XML.Profile_point_common_prefixContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#flight_altitude}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFlight_altitude(FlightParser_XML.Flight_altitudeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#width}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWidth(FlightParser_XML.WidthContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#flight_speed}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFlight_speed(FlightParser_XML.Flight_speedContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#climb_rate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClimb_rate(FlightParser_XML.Climb_rateContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#descend_rate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDescend_rate(FlightParser_XML.Descend_rateContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#value_unit}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValue_unit(FlightParser_XML.Value_unitContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#segments}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSegments(FlightParser_XML.SegmentsContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#segment}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSegment(FlightParser_XML.SegmentContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#segment_mode}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSegment_mode(FlightParser_XML.Segment_modeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#start}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStart(FlightParser_XML.StartContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#end}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEnd(FlightParser_XML.EndContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#latitude}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLatitude(FlightParser_XML.LatitudeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#longitude}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLongitude(FlightParser_XML.LongitudeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#segment_altitude}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSegment_altitude(FlightParser_XML.Segment_altitudeContext ctx);
	/**
	 * Visit a parse tree produced by {@link FlightParser_XML#quantity_unit}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitQuantity_unit(FlightParser_XML.Quantity_unitContext ctx);
}