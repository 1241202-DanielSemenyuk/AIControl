package eapli.aisafe.flight.imports.visitor;

import eapli.aisafe.flight.imports.dto.*;
import output.FlightParser_JSON;
import output.FlightParser_JSONBaseVisitor;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.List;

public class JsonFlightPlanImportVisitor extends FlightParser_JSONBaseVisitor<Object> {

    @Override
    public FlightPlanDTO visitFlight(FlightParser_JSON.FlightContext ctx) {
        String designator = (String) visit(ctx.id());
        String type = (String) visit(ctx.type());
        RouteDTO route = (RouteDTO) visit(ctx.route());
        @SuppressWarnings("unchecked")
        List<LegDTO> legs = (List<LegDTO>) visit(ctx.leg_list());

        return new FlightPlanDTO(designator, type, route, legs);
    }

    @Override
    public String visitId(FlightParser_JSON.IdContext ctx) {
        return extractString(ctx.FLIGHT_DESIGNATOR());
    }

    @Override
    public FlightPlanDTO visitProg(FlightParser_JSON.ProgContext ctx) {
        return visitFlight(ctx.flight(0));
    }

    @Override
    public String visitType(FlightParser_JSON.TypeContext ctx) {
        return (String) visit(ctx.flight_type());
    }

    @Override
    public String visitFlight_type(FlightParser_JSON.Flight_typeContext ctx) {
        return extractString(ctx.FLIGHT_TYPE());
    }

    @Override
    public RouteDTO visitRoute(FlightParser_JSON.RouteContext ctx) {
        String code = (String) visit(ctx.route_code());
        AirportTimeDTO departure = (AirportTimeDTO) visit(ctx.route_departure());
        AirportTimeDTO arrival = (AirportTimeDTO) visit(ctx.route_arrival());
        return new RouteDTO(code, departure, arrival);
    }

    @Override
    public String visitRoute_code(FlightParser_JSON.Route_codeContext ctx) {
        if (ctx.ROUTE_CODE() != null) {
            return extractString(ctx.ROUTE_CODE());
        }
        return extractString(ctx.FLIGHT_DESIGNATOR());
    }

    @Override
    public AirportTimeDTO visitRoute_departure(FlightParser_JSON.Route_departureContext ctx) {
        String airport = extractString(ctx.AIRPORT_CODE());
        AirportTimeDTO timeInfo = (AirportTimeDTO) visit(ctx.route_departure_time());
        return new AirportTimeDTO(airport, timeInfo.date, timeInfo.timeZone, timeInfo.timezoneOffset);
    }

    @Override
    public AirportTimeDTO visitRoute_departure_time(FlightParser_JSON.Route_departure_timeContext ctx) {
        String date = ctx.DATETIME().getText();
        String timeZone = extractString(ctx.TIMEZONE());
        String offset = extractString(ctx.TIMEZONE_OFFSET());
        return new AirportTimeDTO(null, date, timeZone, offset);
    }

    @Override
    public AirportTimeDTO visitRoute_arrival(FlightParser_JSON.Route_arrivalContext ctx) {
        String airport = extractString(ctx.AIRPORT_CODE());
        AirportTimeDTO timeInfo = (AirportTimeDTO) visit(ctx.route_arrival_time());
        return new AirportTimeDTO(airport, timeInfo.date, timeInfo.timeZone, timeInfo.timezoneOffset);
    }

    @Override
    public AirportTimeDTO visitRoute_arrival_time(FlightParser_JSON.Route_arrival_timeContext ctx) {
        String date = ctx.DATETIME().getText();
        String timeZone = extractString(ctx.TIMEZONE());
        String offset = extractString(ctx.TIMEZONE_OFFSET());
        return new AirportTimeDTO(null, date, timeZone, offset);
    }

    @Override
    public List<LegDTO> visitLeg_list(FlightParser_JSON.Leg_listContext ctx) {
        List<LegDTO> legs = new ArrayList<>();
        for (FlightParser_JSON.LegContext legCtx : ctx.leg()) {
            legs.add((LegDTO) visit(legCtx));
        }
        return legs;
    }

    @Override
    public LegDTO visitLeg(FlightParser_JSON.LegContext ctx) {
        AirportTimeDTO departure = (AirportTimeDTO) visit(ctx.leg_departure());
        AirportTimeDTO arrival = (AirportTimeDTO) visit(ctx.leg_arrival());
        ValueUnitDTO fuel = (ValueUnitDTO) visit(ctx.fuel_needed());
        FlightProfileDTO profile = ctx.flight_profile() != null ? (FlightProfileDTO) visit(ctx.flight_profile()) : null;
        @SuppressWarnings("unchecked")
        List<SegmentDTO> segments = (List<SegmentDTO>) visit(ctx.segments());
        return new LegDTO(departure, arrival, fuel, profile, segments);
    }

    @Override
    public AirportTimeDTO visitLeg_departure(FlightParser_JSON.Leg_departureContext ctx) {
        String airport = extractString(ctx.AIRPORT_CODE());
        AirportTimeDTO timeInfo = (AirportTimeDTO) visit(ctx.leg_departure_time());
        return new AirportTimeDTO(airport, timeInfo.date, timeInfo.timeZone, timeInfo.timezoneOffset);
    }

    @Override
    public AirportTimeDTO visitLeg_departure_time(FlightParser_JSON.Leg_departure_timeContext ctx) {
        String date = ctx.DATETIME().getText();
        String timeZone = extractString(ctx.TIMEZONE());
        String offset = extractString(ctx.TIMEZONE_OFFSET());
        return new AirportTimeDTO(null, date, timeZone, offset);
    }

    @Override
    public AirportTimeDTO visitLeg_arrival(FlightParser_JSON.Leg_arrivalContext ctx) {
        String airport = extractString(ctx.AIRPORT_CODE());
        AirportTimeDTO timeInfo = (AirportTimeDTO) visit(ctx.leg_arrival_time());
        return new AirportTimeDTO(airport, timeInfo.date, timeInfo.timeZone, timeInfo.timezoneOffset);
    }

    @Override
    public AirportTimeDTO visitLeg_arrival_time(FlightParser_JSON.Leg_arrival_timeContext ctx) {
        String date = ctx.DATETIME().getText();
        String timeZone = extractString(ctx.TIMEZONE());
        String offset = extractString(ctx.TIMEZONE_OFFSET());
        return new AirportTimeDTO(null, date, timeZone, offset);
    }

    @Override
    public ValueUnitDTO visitFuel_needed(FlightParser_JSON.Fuel_neededContext ctx) {
        Double quantity = Double.parseDouble(ctx.NUMBER().getText());
        String unit = extractString(ctx.UNIT());
        return new ValueUnitDTO(quantity, unit);
    }

    @Override
    public FlightProfileDTO visitFlight_profile(FlightParser_JSON.Flight_profileContext ctx) {
        @SuppressWarnings("unchecked")
        List<ProfilePointDTO> climb = (List<ProfilePointDTO>) visit(ctx.climb_section());
        @SuppressWarnings("unchecked")
        List<ProfilePointDTO> descend = (List<ProfilePointDTO>) visit(ctx.descend_section());
        ProfileSpeedDTO cruise = (ProfileSpeedDTO) visit(ctx.cruise_section());
        return new FlightProfileDTO(climb, descend, cruise);
    }

    @Override
    public List<ProfilePointDTO> visitClimb_section(FlightParser_JSON.Climb_sectionContext ctx) {
        List<ProfilePointDTO> points = new ArrayList<>();
        for (FlightParser_JSON.ClimbContext cCtx : ctx.climb()) {
            points.add((ProfilePointDTO) visit(cCtx));
        }
        return points;
    }

    @Override
    public ProfilePointDTO visitClimb(FlightParser_JSON.ClimbContext ctx) {
        return (ProfilePointDTO) visit(ctx.profile_point_climb());
    }

    @Override
    public ProfilePointDTO visitProfile_point_climb(FlightParser_JSON.Profile_point_climbContext ctx) {
        ProfilePointDTO common = (ProfilePointDTO) visit(ctx.profile_point_common_prefix());
        ValueUnitDTO rate = (ValueUnitDTO) visit(ctx.profile_rate_climb_block());
        return new ProfilePointDTO(common.altitude, common.width, common.speed, rate);
    }

    @Override
    public List<ProfilePointDTO> visitDescend_section(FlightParser_JSON.Descend_sectionContext ctx) {
        List<ProfilePointDTO> points = new ArrayList<>();
        for (FlightParser_JSON.DescendContext dCtx : ctx.descend()) {
            points.add((ProfilePointDTO) visit(dCtx));
        }
        return points;
    }

    @Override
    public ProfilePointDTO visitDescend(FlightParser_JSON.DescendContext ctx) {
        return (ProfilePointDTO) visit(ctx.profile_point_descend());
    }

    @Override
    public ProfilePointDTO visitProfile_point_descend(FlightParser_JSON.Profile_point_descendContext ctx) {
        ProfilePointDTO common = (ProfilePointDTO) visit(ctx.profile_point_common_prefix());
        ValueUnitDTO rate = (ValueUnitDTO) visit(ctx.profile_rate_descend_block());
        return new ProfilePointDTO(common.altitude, common.width, common.speed, rate);
    }

    @Override
    public ProfilePointDTO visitProfile_point_common_prefix(FlightParser_JSON.Profile_point_common_prefixContext ctx) {
        ValueUnitDTO alt = (ValueUnitDTO) visit(ctx.profile_altitude_block());
        Double width = (Double) visit(ctx.width());
        ValueUnitDTO speed = (ValueUnitDTO) visit(ctx.profile_speed_block());
        return new ProfilePointDTO(alt, width, speed, null);
    }

    @Override
    public Double visitWidth(FlightParser_JSON.WidthContext ctx) {
        return Double.parseDouble(ctx.NUMBER().getText());
    }

    @Override
    public ProfileSpeedDTO visitCruise_section(FlightParser_JSON.Cruise_sectionContext ctx) {
        ValueUnitDTO speed = (ValueUnitDTO) visit(ctx.profile_speed_block());
        return new ProfileSpeedDTO(speed);
    }

    @Override
    public List<SegmentDTO> visitSegments(FlightParser_JSON.SegmentsContext ctx) {
        List<SegmentDTO> segments = new ArrayList<>();
        for (FlightParser_JSON.SegmentContext sCtx : ctx.segment()) {
            segments.add((SegmentDTO) visit(sCtx));
        }
        return segments;
    }

    @Override
    public SegmentDTO visitSegment(FlightParser_JSON.SegmentContext ctx) {
        String mode = (String) visit(ctx.flight_mode());
        CoordinateDTO start = (CoordinateDTO) visit(ctx.start_node());
        CoordinateDTO end = (CoordinateDTO) visit(ctx.end_node());
        return new SegmentDTO(mode, start, end);
    }

    @Override
    public String visitFlight_mode(FlightParser_JSON.Flight_modeContext ctx) {
        return extractString(ctx.FLIGHT_MODE());
    }

    @Override
    public CoordinateDTO visitStart_node(FlightParser_JSON.Start_nodeContext ctx) {
        return (CoordinateDTO) visit(ctx.coordinates_block());
    }

    @Override
    public CoordinateDTO visitEnd_node(FlightParser_JSON.End_nodeContext ctx) {
        return (CoordinateDTO) visit(ctx.coordinates_block());
    }

    @Override
    public CoordinateDTO visitCoordinates_block(FlightParser_JSON.Coordinates_blockContext ctx) {
        Double lat = (Double) visit(ctx.latitude());
        Double lon = (Double) visit(ctx.longitude());
        ValueUnitDTO alt = (ValueUnitDTO) visit(ctx.segment_altitude_block());
        return new CoordinateDTO(lat, lon, alt);
    }

    @Override
    public Double visitLatitude(FlightParser_JSON.LatitudeContext ctx) {
        return Double.parseDouble(ctx.NUMBER().getText());
    }

    @Override
    public Double visitLongitude(FlightParser_JSON.LongitudeContext ctx) {
        return Double.parseDouble(ctx.NUMBER().getText());
    }

    @Override
    public ValueUnitDTO visitSegment_altitude_block(FlightParser_JSON.Segment_altitude_blockContext ctx) {
        Double value = Double.parseDouble(ctx.NUMBER().getText());
        String unit = extractString(ctx.UNIT());
        return new ValueUnitDTO(value, unit);
    }

    @Override
    public ValueUnitDTO visitProfile_altitude_block(FlightParser_JSON.Profile_altitude_blockContext ctx) {
        return (ValueUnitDTO) visit(ctx.profile_value_unit_block());
    }

    @Override
    public ValueUnitDTO visitProfile_speed_block(FlightParser_JSON.Profile_speed_blockContext ctx) {
        return (ValueUnitDTO) visit(ctx.profile_value_unit_block());
    }

    @Override
    public ValueUnitDTO visitProfile_rate_climb_block(FlightParser_JSON.Profile_rate_climb_blockContext ctx) {
        return (ValueUnitDTO) visit(ctx.profile_value_unit_block());
    }

    @Override
    public ValueUnitDTO visitProfile_rate_descend_block(FlightParser_JSON.Profile_rate_descend_blockContext ctx) {
        return (ValueUnitDTO) visit(ctx.profile_value_unit_block());
    }

    @Override
    public ValueUnitDTO visitProfile_value_unit_block(FlightParser_JSON.Profile_value_unit_blockContext ctx) {
        Double val = Double.parseDouble(ctx.NUMBER().getText());
        String unit = extractString(ctx.UNIT());
        return new ValueUnitDTO(val, unit);
    }

    private String extractString(TerminalNode node) {
        if (node == null) return null;
        String text = node.getText();
        if (text.startsWith("\"") && text.endsWith("\"")) {
            return text.substring(1, text.length() - 1);
        }
        return text;
    }

    private String extractString(List<TerminalNode> nodes) {
        if (nodes != null && !nodes.isEmpty()) {
            return extractString(nodes.get(0));
        }
        return null;
    }
}
