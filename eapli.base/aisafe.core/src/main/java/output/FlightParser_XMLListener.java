// Generated from /Users/daniel/Documents/GitHub/sem4pi2526-sem4pi2526_2dj1/eapli.base/aisafe.core/DSL/US083/grammars/FlightParser_XML.g4 by ANTLR 4.13.1
package output;
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link FlightParser_XML}.
 */
public interface FlightParser_XMLListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#prog}.
	 * @param ctx the parse tree
	 */
	void enterProg(FlightParser_XML.ProgContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#prog}.
	 * @param ctx the parse tree
	 */
	void exitProg(FlightParser_XML.ProgContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#flight}.
	 * @param ctx the parse tree
	 */
	void enterFlight(FlightParser_XML.FlightContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#flight}.
	 * @param ctx the parse tree
	 */
	void exitFlight(FlightParser_XML.FlightContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#id}.
	 * @param ctx the parse tree
	 */
	void enterId(FlightParser_XML.IdContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#id}.
	 * @param ctx the parse tree
	 */
	void exitId(FlightParser_XML.IdContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#type}.
	 * @param ctx the parse tree
	 */
	void enterType(FlightParser_XML.TypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#type}.
	 * @param ctx the parse tree
	 */
	void exitType(FlightParser_XML.TypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#route}.
	 * @param ctx the parse tree
	 */
	void enterRoute(FlightParser_XML.RouteContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#route}.
	 * @param ctx the parse tree
	 */
	void exitRoute(FlightParser_XML.RouteContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#route_code}.
	 * @param ctx the parse tree
	 */
	void enterRoute_code(FlightParser_XML.Route_codeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#route_code}.
	 * @param ctx the parse tree
	 */
	void exitRoute_code(FlightParser_XML.Route_codeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#departure}.
	 * @param ctx the parse tree
	 */
	void enterDeparture(FlightParser_XML.DepartureContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#departure}.
	 * @param ctx the parse tree
	 */
	void exitDeparture(FlightParser_XML.DepartureContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#arrival}.
	 * @param ctx the parse tree
	 */
	void enterArrival(FlightParser_XML.ArrivalContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#arrival}.
	 * @param ctx the parse tree
	 */
	void exitArrival(FlightParser_XML.ArrivalContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#airport}.
	 * @param ctx the parse tree
	 */
	void enterAirport(FlightParser_XML.AirportContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#airport}.
	 * @param ctx the parse tree
	 */
	void exitAirport(FlightParser_XML.AirportContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#time}.
	 * @param ctx the parse tree
	 */
	void enterTime(FlightParser_XML.TimeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#time}.
	 * @param ctx the parse tree
	 */
	void exitTime(FlightParser_XML.TimeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#date}.
	 * @param ctx the parse tree
	 */
	void enterDate(FlightParser_XML.DateContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#date}.
	 * @param ctx the parse tree
	 */
	void exitDate(FlightParser_XML.DateContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#timezone}.
	 * @param ctx the parse tree
	 */
	void enterTimezone(FlightParser_XML.TimezoneContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#timezone}.
	 * @param ctx the parse tree
	 */
	void exitTimezone(FlightParser_XML.TimezoneContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#timezone_offset}.
	 * @param ctx the parse tree
	 */
	void enterTimezone_offset(FlightParser_XML.Timezone_offsetContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#timezone_offset}.
	 * @param ctx the parse tree
	 */
	void exitTimezone_offset(FlightParser_XML.Timezone_offsetContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#legs}.
	 * @param ctx the parse tree
	 */
	void enterLegs(FlightParser_XML.LegsContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#legs}.
	 * @param ctx the parse tree
	 */
	void exitLegs(FlightParser_XML.LegsContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#leg}.
	 * @param ctx the parse tree
	 */
	void enterLeg(FlightParser_XML.LegContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#leg}.
	 * @param ctx the parse tree
	 */
	void exitLeg(FlightParser_XML.LegContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#fuel}.
	 * @param ctx the parse tree
	 */
	void enterFuel(FlightParser_XML.FuelContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#fuel}.
	 * @param ctx the parse tree
	 */
	void exitFuel(FlightParser_XML.FuelContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#quantity}.
	 * @param ctx the parse tree
	 */
	void enterQuantity(FlightParser_XML.QuantityContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#quantity}.
	 * @param ctx the parse tree
	 */
	void exitQuantity(FlightParser_XML.QuantityContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#unit}.
	 * @param ctx the parse tree
	 */
	void enterUnit(FlightParser_XML.UnitContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#unit}.
	 * @param ctx the parse tree
	 */
	void exitUnit(FlightParser_XML.UnitContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#flight_profile}.
	 * @param ctx the parse tree
	 */
	void enterFlight_profile(FlightParser_XML.Flight_profileContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#flight_profile}.
	 * @param ctx the parse tree
	 */
	void exitFlight_profile(FlightParser_XML.Flight_profileContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#climb}.
	 * @param ctx the parse tree
	 */
	void enterClimb(FlightParser_XML.ClimbContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#climb}.
	 * @param ctx the parse tree
	 */
	void exitClimb(FlightParser_XML.ClimbContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#descend}.
	 * @param ctx the parse tree
	 */
	void enterDescend(FlightParser_XML.DescendContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#descend}.
	 * @param ctx the parse tree
	 */
	void exitDescend(FlightParser_XML.DescendContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#cruise}.
	 * @param ctx the parse tree
	 */
	void enterCruise(FlightParser_XML.CruiseContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#cruise}.
	 * @param ctx the parse tree
	 */
	void exitCruise(FlightParser_XML.CruiseContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#flight_climb}.
	 * @param ctx the parse tree
	 */
	void enterFlight_climb(FlightParser_XML.Flight_climbContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#flight_climb}.
	 * @param ctx the parse tree
	 */
	void exitFlight_climb(FlightParser_XML.Flight_climbContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#flight_descend}.
	 * @param ctx the parse tree
	 */
	void enterFlight_descend(FlightParser_XML.Flight_descendContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#flight_descend}.
	 * @param ctx the parse tree
	 */
	void exitFlight_descend(FlightParser_XML.Flight_descendContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#profile_point_climb}.
	 * @param ctx the parse tree
	 */
	void enterProfile_point_climb(FlightParser_XML.Profile_point_climbContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#profile_point_climb}.
	 * @param ctx the parse tree
	 */
	void exitProfile_point_climb(FlightParser_XML.Profile_point_climbContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#profile_point_descend}.
	 * @param ctx the parse tree
	 */
	void enterProfile_point_descend(FlightParser_XML.Profile_point_descendContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#profile_point_descend}.
	 * @param ctx the parse tree
	 */
	void exitProfile_point_descend(FlightParser_XML.Profile_point_descendContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#profile_point_common_prefix}.
	 * @param ctx the parse tree
	 */
	void enterProfile_point_common_prefix(FlightParser_XML.Profile_point_common_prefixContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#profile_point_common_prefix}.
	 * @param ctx the parse tree
	 */
	void exitProfile_point_common_prefix(FlightParser_XML.Profile_point_common_prefixContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#flight_altitude}.
	 * @param ctx the parse tree
	 */
	void enterFlight_altitude(FlightParser_XML.Flight_altitudeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#flight_altitude}.
	 * @param ctx the parse tree
	 */
	void exitFlight_altitude(FlightParser_XML.Flight_altitudeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#width}.
	 * @param ctx the parse tree
	 */
	void enterWidth(FlightParser_XML.WidthContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#width}.
	 * @param ctx the parse tree
	 */
	void exitWidth(FlightParser_XML.WidthContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#flight_speed}.
	 * @param ctx the parse tree
	 */
	void enterFlight_speed(FlightParser_XML.Flight_speedContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#flight_speed}.
	 * @param ctx the parse tree
	 */
	void exitFlight_speed(FlightParser_XML.Flight_speedContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#climb_rate}.
	 * @param ctx the parse tree
	 */
	void enterClimb_rate(FlightParser_XML.Climb_rateContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#climb_rate}.
	 * @param ctx the parse tree
	 */
	void exitClimb_rate(FlightParser_XML.Climb_rateContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#descend_rate}.
	 * @param ctx the parse tree
	 */
	void enterDescend_rate(FlightParser_XML.Descend_rateContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#descend_rate}.
	 * @param ctx the parse tree
	 */
	void exitDescend_rate(FlightParser_XML.Descend_rateContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#value_unit}.
	 * @param ctx the parse tree
	 */
	void enterValue_unit(FlightParser_XML.Value_unitContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#value_unit}.
	 * @param ctx the parse tree
	 */
	void exitValue_unit(FlightParser_XML.Value_unitContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#segments}.
	 * @param ctx the parse tree
	 */
	void enterSegments(FlightParser_XML.SegmentsContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#segments}.
	 * @param ctx the parse tree
	 */
	void exitSegments(FlightParser_XML.SegmentsContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#segment}.
	 * @param ctx the parse tree
	 */
	void enterSegment(FlightParser_XML.SegmentContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#segment}.
	 * @param ctx the parse tree
	 */
	void exitSegment(FlightParser_XML.SegmentContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#segment_mode}.
	 * @param ctx the parse tree
	 */
	void enterSegment_mode(FlightParser_XML.Segment_modeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#segment_mode}.
	 * @param ctx the parse tree
	 */
	void exitSegment_mode(FlightParser_XML.Segment_modeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#start}.
	 * @param ctx the parse tree
	 */
	void enterStart(FlightParser_XML.StartContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#start}.
	 * @param ctx the parse tree
	 */
	void exitStart(FlightParser_XML.StartContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#end}.
	 * @param ctx the parse tree
	 */
	void enterEnd(FlightParser_XML.EndContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#end}.
	 * @param ctx the parse tree
	 */
	void exitEnd(FlightParser_XML.EndContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#latitude}.
	 * @param ctx the parse tree
	 */
	void enterLatitude(FlightParser_XML.LatitudeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#latitude}.
	 * @param ctx the parse tree
	 */
	void exitLatitude(FlightParser_XML.LatitudeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#longitude}.
	 * @param ctx the parse tree
	 */
	void enterLongitude(FlightParser_XML.LongitudeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#longitude}.
	 * @param ctx the parse tree
	 */
	void exitLongitude(FlightParser_XML.LongitudeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#segment_altitude}.
	 * @param ctx the parse tree
	 */
	void enterSegment_altitude(FlightParser_XML.Segment_altitudeContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#segment_altitude}.
	 * @param ctx the parse tree
	 */
	void exitSegment_altitude(FlightParser_XML.Segment_altitudeContext ctx);
	/**
	 * Enter a parse tree produced by {@link FlightParser_XML#quantity_unit}.
	 * @param ctx the parse tree
	 */
	void enterQuantity_unit(FlightParser_XML.Quantity_unitContext ctx);
	/**
	 * Exit a parse tree produced by {@link FlightParser_XML#quantity_unit}.
	 * @param ctx the parse tree
	 */
	void exitQuantity_unit(FlightParser_XML.Quantity_unitContext ctx);
}