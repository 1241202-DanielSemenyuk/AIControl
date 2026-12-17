package eapli.aisafe.flight.imports.visitor;

import eapli.aisafe.flight.imports.dto.*;
import output.FlightParser_XML;
import output.FlightParser_XMLBaseVisitor;

import java.util.ArrayList;
import java.util.List;

public class XMLFlightPlanImportVisitor extends FlightParser_XMLBaseVisitor<Object> {

    @Override
    public FlightPlanDTO visitProg(FlightParser_XML.ProgContext ctx) {
        return visitFlight(ctx.flight());
    }

    @Override
    public FlightPlanDTO visitFlight(FlightParser_XML.FlightContext ctx) {

        String designator = (String) visit(ctx.id());
        String type = (String) visit(ctx.type());
        RouteDTO route = (RouteDTO) visit(ctx.route());

        @SuppressWarnings("unchecked")
        List<LegDTO> legs = (List<LegDTO>) visit(ctx.legs());

        return new FlightPlanDTO(
                designator,
                type,
                route,
                legs
        );
    }

    @Override
    public String visitId(FlightParser_XML.IdContext ctx) {
        return ctx.FLIGHT_DESIGNATOR().getText();
    }

    @Override
    public String visitType(FlightParser_XML.TypeContext ctx) {
        return ctx.FLIGHT_TYPE().getText();
    }

    @Override
    public RouteDTO visitRoute(FlightParser_XML.RouteContext ctx) {

        String code = (String) visit(ctx.route_code());

        AirportTimeDTO departure =
                (AirportTimeDTO) visit(ctx.departure());

        AirportTimeDTO arrival =
                (AirportTimeDTO) visit(ctx.arrival());

        return new RouteDTO(
                code,
                departure,
                arrival
        );
    }

    @Override
    public String visitRoute_code(FlightParser_XML.Route_codeContext ctx) {

        if (ctx.ROUTE_CODE() != null) {
            return ctx.ROUTE_CODE().getText();
        }

        return ctx.FLIGHT_DESIGNATOR().getText();
    }

    @Override
    public AirportTimeDTO visitDeparture(FlightParser_XML.DepartureContext ctx) {

        String airport =
                (String) visit(ctx.airport());

        AirportTimeDTO time =
                (AirportTimeDTO) visit(ctx.time());

        return new AirportTimeDTO(
                airport,
                time.date,
                time.timeZone,
                time.timezoneOffset
        );
    }

    @Override
    public AirportTimeDTO visitArrival(FlightParser_XML.ArrivalContext ctx) {

        String airport =
                (String) visit(ctx.airport());

        AirportTimeDTO time =
                (AirportTimeDTO) visit(ctx.time());

        return new AirportTimeDTO(
                airport,
                time.date,
                time.timeZone,
                time.timezoneOffset
        );
    }

    @Override
    public String visitAirport(FlightParser_XML.AirportContext ctx) {
        return ctx.AIRPORT_CODE().getText();
    }

    @Override
    public AirportTimeDTO visitTime(FlightParser_XML.TimeContext ctx) {

        String date =
                (String) visit(ctx.date());

        String timezone =
                (String) visit(ctx.timezone());

        String offset =
                (String) visit(ctx.timezone_offset());

        return new AirportTimeDTO(
                null,
                date,
                timezone,
                offset
        );
    }

    @Override
    public String visitDate(FlightParser_XML.DateContext ctx) {
        return ctx.DATETIME().getText();
    }

    @Override
    public String visitTimezone(FlightParser_XML.TimezoneContext ctx) {
        return ctx.TIMEZONE().getText();
    }

    @Override
    public String visitTimezone_offset(FlightParser_XML.Timezone_offsetContext ctx) {
        return ctx.TIMEZONE_OFFSET().getText();
    }

    @Override
    public List<LegDTO> visitLegs(FlightParser_XML.LegsContext ctx) {

        List<LegDTO> legs = new ArrayList<>();

        for (FlightParser_XML.LegContext legCtx : ctx.leg()) {
            legs.add((LegDTO) visit(legCtx));
        }

        return legs;
    }

    @Override
    public LegDTO visitLeg(FlightParser_XML.LegContext ctx) {

        AirportTimeDTO departure =
                (AirportTimeDTO) visit(ctx.departure());

        AirportTimeDTO arrival =
                (AirportTimeDTO) visit(ctx.arrival());

        ValueUnitDTO fuel =
                (ValueUnitDTO) visit(ctx.fuel());

        FlightProfileDTO profile =
                ctx.flight_profile() != null
                        ? (FlightProfileDTO) visit(ctx.flight_profile())
                        : null;

        @SuppressWarnings("unchecked")
        List<SegmentDTO> segments =
                (List<SegmentDTO>) visit(ctx.segments());

        return new LegDTO(
                departure,
                arrival,
                fuel,
                profile,
                segments
        );
    }

    @Override
    public ValueUnitDTO visitFuel(FlightParser_XML.FuelContext ctx) {

        Double quantity =
                (Double) visit(ctx.quantity());

        String unit =
                (String) visit(ctx.unit());

        return new ValueUnitDTO(
                quantity,
                unit
        );
    }

    @Override
    public Double visitQuantity(FlightParser_XML.QuantityContext ctx) {
        return Double.parseDouble(ctx.NUMBER().getText());
    }

    @Override
    public String visitUnit(FlightParser_XML.UnitContext ctx) {
        return ctx.UNIT().getText();
    }

    @Override
    public FlightProfileDTO visitFlight_profile(
            FlightParser_XML.Flight_profileContext ctx) {

        @SuppressWarnings("unchecked")
        List<ProfilePointDTO> climb =
                (List<ProfilePointDTO>) visit(ctx.climb());

        @SuppressWarnings("unchecked")
        List<ProfilePointDTO> descend =
                (List<ProfilePointDTO>) visit(ctx.descend());

        ProfileSpeedDTO cruise =
                (ProfileSpeedDTO) visit(ctx.cruise());

        return new FlightProfileDTO(
                climb,
                descend,
                cruise
        );
    }

    @Override
    public List<ProfilePointDTO> visitClimb(
            FlightParser_XML.ClimbContext ctx) {

        List<ProfilePointDTO> points =
                new ArrayList<>();

        for (FlightParser_XML.Flight_climbContext c :
                ctx.flight_climb()) {

            points.add(
                    (ProfilePointDTO) visit(c)
            );
        }

        return points;
    }

    @Override
    public ProfilePointDTO visitFlight_climb(
            FlightParser_XML.Flight_climbContext ctx) {

        return (ProfilePointDTO)
                visit(ctx.profile_point_climb());
    }

    @Override
    public ProfilePointDTO visitProfile_point_climb(
            FlightParser_XML.Profile_point_climbContext ctx) {

        ProfilePointDTO common =
                (ProfilePointDTO)
                        visit(ctx.profile_point_common_prefix());

        ValueUnitDTO rate =
                (ValueUnitDTO)
                        visit(ctx.climb_rate());

        return new ProfilePointDTO(
                common.altitude,
                common.width,
                common.speed,
                rate
        );
    }

    @Override
    public List<ProfilePointDTO> visitDescend(
            FlightParser_XML.DescendContext ctx) {

        List<ProfilePointDTO> points =
                new ArrayList<>();

        for (FlightParser_XML.Flight_descendContext d :
                ctx.flight_descend()) {

            points.add(
                    (ProfilePointDTO) visit(d)
            );
        }

        return points;
    }

    @Override
    public ProfilePointDTO visitFlight_descend(
            FlightParser_XML.Flight_descendContext ctx) {

        return (ProfilePointDTO)
                visit(ctx.profile_point_descend());
    }

    @Override
    public ProfilePointDTO visitProfile_point_descend(
            FlightParser_XML.Profile_point_descendContext ctx) {

        ProfilePointDTO common =
                (ProfilePointDTO)
                        visit(ctx.profile_point_common_prefix());

        ValueUnitDTO rate =
                (ValueUnitDTO)
                        visit(ctx.descend_rate());

        return new ProfilePointDTO(
                common.altitude,
                common.width,
                common.speed,
                rate
        );
    }

    @Override
    public ProfilePointDTO visitProfile_point_common_prefix(
            FlightParser_XML.Profile_point_common_prefixContext ctx) {

        ValueUnitDTO altitude =
                (ValueUnitDTO) visit(ctx.flight_altitude());

        Double width =
                (Double) visit(ctx.width());

        ValueUnitDTO speed =
                (ValueUnitDTO) visit(ctx.flight_speed());

        return new ProfilePointDTO(
                altitude,
                width,
                speed,
                null
        );
    }

    @Override
    public ValueUnitDTO visitFlight_altitude(
            FlightParser_XML.Flight_altitudeContext ctx) {

        return (ValueUnitDTO)
                visit(ctx.value_unit());
    }

    @Override
    public Double visitWidth(
            FlightParser_XML.WidthContext ctx) {

        return Double.parseDouble(
                ctx.NUMBER().getText()
        );
    }

    @Override
    public ValueUnitDTO visitFlight_speed(
            FlightParser_XML.Flight_speedContext ctx) {

        return (ValueUnitDTO)
                visit(ctx.value_unit());
    }

    @Override
    public ValueUnitDTO visitClimb_rate(
            FlightParser_XML.Climb_rateContext ctx) {

        return (ValueUnitDTO)
                visit(ctx.value_unit());
    }

    @Override
    public ValueUnitDTO visitDescend_rate(
            FlightParser_XML.Descend_rateContext ctx) {

        return (ValueUnitDTO)
                visit(ctx.value_unit());
    }

    @Override
    public ProfileSpeedDTO visitCruise(
            FlightParser_XML.CruiseContext ctx) {

        ValueUnitDTO speed =
                (ValueUnitDTO)
                        visit(ctx.flight_speed());

        return new ProfileSpeedDTO(speed);
    }

    @Override
    public ValueUnitDTO visitValue_unit(
            FlightParser_XML.Value_unitContext ctx) {

        Double value =
                Double.parseDouble(
                        ctx.NUMBER().getText()
                );

        String unit =
                ctx.UNIT().getText();

        return new ValueUnitDTO(
                value,
                unit
        );
    }

    @Override
    public List<SegmentDTO> visitSegments(
            FlightParser_XML.SegmentsContext ctx) {

        List<SegmentDTO> segments =
                new ArrayList<>();

        for (FlightParser_XML.SegmentContext s :
                ctx.segment()) {

            segments.add(
                    (SegmentDTO) visit(s)
            );
        }

        return segments;
    }

    @Override
    public SegmentDTO visitSegment(
            FlightParser_XML.SegmentContext ctx) {

        String mode =
                (String) visit(ctx.segment_mode());

        CoordinateDTO start =
                (CoordinateDTO) visit(ctx.start());

        CoordinateDTO end =
                (CoordinateDTO) visit(ctx.end());

        return new SegmentDTO(
                mode,
                start,
                end
        );
    }

    @Override
    public String visitSegment_mode(
            FlightParser_XML.Segment_modeContext ctx) {

        return ctx.FLIGHT_MODE().getText();
    }

    @Override
    public CoordinateDTO visitStart(
            FlightParser_XML.StartContext ctx) {

        Double lat =
                (Double) visit(ctx.latitude());

        Double lon =
                (Double) visit(ctx.longitude());

        ValueUnitDTO alt =
                (ValueUnitDTO)
                        visit(ctx.segment_altitude());

        return new CoordinateDTO(
                lat,
                lon,
                alt
        );
    }

    @Override
    public CoordinateDTO visitEnd(
            FlightParser_XML.EndContext ctx) {

        Double lat =
                (Double) visit(ctx.latitude());

        Double lon =
                (Double) visit(ctx.longitude());

        ValueUnitDTO alt =
                (ValueUnitDTO)
                        visit(ctx.segment_altitude());

        return new CoordinateDTO(
                lat,
                lon,
                alt
        );
    }

    @Override
    public Double visitLatitude(
            FlightParser_XML.LatitudeContext ctx) {

        return Double.parseDouble(
                ctx.NUMBER().getText()
        );
    }

    @Override
    public Double visitLongitude(
            FlightParser_XML.LongitudeContext ctx) {

        return Double.parseDouble(
                ctx.NUMBER().getText()
        );
    }

    @Override
    public ValueUnitDTO visitSegment_altitude(
            FlightParser_XML.Segment_altitudeContext ctx) {

        return (ValueUnitDTO)
                visit(ctx.quantity_unit());
    }

    @Override
    public ValueUnitDTO visitQuantity_unit(
            FlightParser_XML.Quantity_unitContext ctx) {

        Double value =
                Double.parseDouble(
                        ctx.NUMBER().getText()
                );

        String unit =
                ctx.UNIT().getText();

        return new ValueUnitDTO(
                value,
                unit
        );
    }
}