package eapli.aisafe.flight.imports.validation;

import eapli.aisafe.flight.imports.dto.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FlightPlanSemanticValidatorTest {

    private FlightPlanSemanticValidator validator;

    @BeforeEach
    void setUp() {
        validator = new FlightPlanSemanticValidator();
    }



    private AirportTimeDTO time(String airport, String date) {
        return new AirportTimeDTO(airport, date, "UTC", "+0");
    }

    private CoordinateDTO coord(double lat, double lon, double alt) {
        return new CoordinateDTO(lat, lon, new ValueUnitDTO(alt, "m"));
    }

    private SegmentDTO segment(CoordinateDTO start, CoordinateDTO end) {
        return new SegmentDTO("cruise", start, end);
    }

    private LegDTO leg(AirportTimeDTO departure, AirportTimeDTO arrival,
                       double fuel, List<SegmentDTO> segments) {
        return new LegDTO(departure, arrival, new ValueUnitDTO(fuel, "kg"), null, segments);
    }

    private FlightPlanDTO plan(String type, RouteDTO route, List<LegDTO> legs) {
        return new FlightPlanDTO("TP1234", type, route, legs);
    }

    private SegmentDTO defaultSegment() {
        return segment(
                coord(41.242, -8.678, 50.0),
                coord(40.416, -3.703, 9500.0)
        );
    }

    private LegDTO defaultLeg(String depAirport, String depDate,
                              String arrAirport, String arrDate) {
        return leg(
                time(depAirport, depDate),
                time(arrAirport, arrDate),
                4200.0,
                List.of(defaultSegment())
        );
    }

    private FlightPlanDTO validSingleLegPlan() {
        LegDTO leg = defaultLeg("LPPR", "2026-05-14T09:00", "LEMD", "2026-05-14T10:15");
        RouteDTO route = new RouteDTO("TP123",
                time("LPPR", "2026-05-14T09:00"),
                time("LEMD", "2026-05-14T10:15"));
        return plan("regular", route, List.of(leg));
    }



    @Test
    void shouldPassForValidSingleLegPlan() {
        ValidationResult result = validator.validate(validSingleLegPlan());
        assertFalse(result.hasErrors(), result.errors().toString());
    }

    @Test
    void shouldPassForValidMultiLegPlan() {
        LegDTO leg1 = defaultLeg("LPPR", "2026-05-14T09:00", "LEMD", "2026-05-14T10:15");
        LegDTO leg2 = defaultLeg("LEMD", "2026-05-14T11:00", "LFPG", "2026-05-14T13:30");
        RouteDTO route = new RouteDTO("TP123",
                time("LPPR", "2026-05-14T09:00"),
                time("LFPG", "2026-05-14T13:30"));
        FlightPlanDTO dto = plan("regular", route, List.of(leg1, leg2));

        ValidationResult result = validator.validate(dto);
        assertFalse(result.hasErrors(), result.errors().toString());
    }


    @Test
    void shouldAcceptCharterFlightType() {
        LegDTO leg = defaultLeg("LPPR", "2026-05-14T09:00", "LEMD", "2026-05-14T10:15");
        RouteDTO route = new RouteDTO("TP123",
                time("LPPR", "2026-05-14T09:00"),
                time("LEMD", "2026-05-14T10:15"));
        FlightPlanDTO dto = plan("charter", route, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertFalse(result.hasErrors(), result.errors().toString());
    }



    @Test
    void shouldRejectZeroFuel() {
        LegDTO leg = leg(
                time("LPPR", "2026-05-14T09:00"),
                time("LEMD", "2026-05-14T10:15"),
                0.0,
                List.of(defaultSegment()));
        FlightPlanDTO dto = plan("regular", null, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("fuel")));
    }

    @Test
    void shouldRejectNegativeFuel() {
        LegDTO leg = leg(
                time("LPPR", "2026-05-14T09:00"),
                time("LEMD", "2026-05-14T10:15"),
                -100.0,
                List.of(defaultSegment()));
        FlightPlanDTO dto = plan("regular", null, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("fuel")));
    }



    @Test
    void shouldRejectLegWithNoSegments() {
        LegDTO leg = leg(
                time("LPPR", "2026-05-14T09:00"),
                time("LEMD", "2026-05-14T10:15"),
                4200.0,
                List.of());
        FlightPlanDTO dto = plan("regular", null, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("segment")));
    }

    @Test
    void shouldRejectSegmentWithIdenticalStartAndEnd() {
        CoordinateDTO same = coord(41.242, -8.678, 50.0);
        LegDTO leg = leg(
                time("LPPR", "2026-05-14T09:00"),
                time("LEMD", "2026-05-14T10:15"),
                4200.0,
                List.of(segment(same, same)));
        FlightPlanDTO dto = plan("regular", null, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("identical")));
    }

    @Test
    void shouldRejectDisconnectedSegmentsWithinLeg() {
        SegmentDTO seg1 = segment(coord(41.0, -8.0, 100.0), coord(42.0, -7.0, 200.0));
        SegmentDTO seg2 = segment(coord(99.0, -1.0, 300.0), coord(43.0, -6.0, 400.0));
        LegDTO leg = leg(
                time("LPPR", "2026-05-14T09:00"),
                time("LEMD", "2026-05-14T10:15"),
                4200.0,
                List.of(seg1, seg2));
        FlightPlanDTO dto = plan("regular", null, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("Segment")));
    }


    @Test
    void shouldRejectRepeatedAirport() {
        LegDTO leg1 = defaultLeg("LPPR", "2026-05-14T09:00", "LEMD", "2026-05-14T10:15");
        LegDTO leg2 = defaultLeg("LEMD", "2026-05-14T11:00", "LPPR", "2026-05-14T12:30");
        FlightPlanDTO dto = plan("regular", null, List.of(leg1, leg2));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("loop detected")));
    }


    @Test
    void shouldRejectMismatchedAirportsBetweenLegs() {
        LegDTO leg1 = defaultLeg("LPPR", "2026-05-14T09:00", "LEMD", "2026-05-14T10:15");
        LegDTO leg2 = defaultLeg("LFPG", "2026-05-14T11:00", "EGLL", "2026-05-14T12:00");
        FlightPlanDTO dto = plan("regular", null, List.of(leg1, leg2));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("arrival airport")));
    }


    @Test
    void shouldRejectArrivalAfterNextDeparture() {
        LegDTO leg1 = defaultLeg("LPPR", "2026-05-14T09:00", "LEMD", "2026-05-14T11:00");
        LegDTO leg2 = defaultLeg("LEMD", "2026-05-14T10:00", "LFPG", "2026-05-14T13:00");
        FlightPlanDTO dto = plan("regular", null, List.of(leg1, leg2));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("arrival time")));
    }

    @Test
    void shouldRejectArrivalEqualToNextDeparture() {
        LegDTO leg1 = defaultLeg("LPPR", "2026-05-14T09:00", "LEMD", "2026-05-14T11:00");
        LegDTO leg2 = defaultLeg("LEMD", "2026-05-14T11:00", "LFPG", "2026-05-14T13:00");
        FlightPlanDTO dto = plan("regular", null, List.of(leg1, leg2));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("arrival time")));
    }

    @Test
    void shouldRejectLegArrivalBeforeDeparture() {
        LegDTO leg = defaultLeg("LPPR", "2026-05-14T12:00", "LEMD", "2026-05-14T10:15");
        FlightPlanDTO dto = plan("regular", null, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("must precede arrival time")));
    }

    @Test
    void shouldRejectRouteArrivalBeforeDeparture() {
        LegDTO leg = defaultLeg("LPPR", "2026-05-14T09:00", "LEMD", "2026-05-14T10:15");
        RouteDTO route = new RouteDTO("TP123",
                time("LPPR", "2026-05-14T12:00"),
                time("LEMD", "2026-05-14T10:15"));
        FlightPlanDTO dto = plan("regular", route, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("Route: departure time")));
    }



    @Test
    void shouldRejectRouteOriginMismatch() {
        LegDTO leg = defaultLeg("LPPR", "2026-05-14T09:00", "LEMD", "2026-05-14T10:15");
        RouteDTO route = new RouteDTO("TP123",
                time("EGLL", "2026-05-14T09:00"),
                time("LEMD", "2026-05-14T10:15"));
        FlightPlanDTO dto = plan("regular", route, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("Route origin")));
    }

    @Test
    void shouldRejectRouteDestinationMismatch() {
        LegDTO leg = defaultLeg("LPPR", "2026-05-14T09:00", "LEMD", "2026-05-14T10:15");
        RouteDTO route = new RouteDTO("TP123",
                time("LPPR", "2026-05-14T09:00"),
                time("EGLL", "2026-05-14T10:15"));
        FlightPlanDTO dto = plan("regular", route, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("Route destination")));
    }


    @Test
    void shouldRejectLatitudeOutOfRange() {
        CoordinateDTO badCoord = coord(95.0, -8.678, 50.0);
        LegDTO leg = leg(
                time("LPPR", "2026-05-14T09:00"),
                time("LEMD", "2026-05-14T10:15"),
                4200.0,
                List.of(segment(badCoord, coord(40.416, -3.703, 9500.0))));
        FlightPlanDTO dto = plan("regular", null, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("latitude")));
    }

    @Test
    void shouldRejectLongitudeOutOfRange() {
        CoordinateDTO badCoord = coord(41.242, 200.0, 50.0);
        LegDTO leg = leg(
                time("LPPR", "2026-05-14T09:00"),
                time("LEMD", "2026-05-14T10:15"),
                4200.0,
                List.of(segment(badCoord, coord(40.416, -3.703, 9500.0))));
        FlightPlanDTO dto = plan("regular", null, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("longitude")));
    }



    @Test
    void shouldThrowOnNullDto() {
        assertThrows(IllegalArgumentException.class, () -> validator.validate(null));
    }

    @Test
    void shouldRejectEmptyLegList() {
        FlightPlanDTO dto = plan("regular", null, List.of());

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("leg")));
    }

    @Test
    void shouldRejectNegativeAltitude() {
        CoordinateDTO badCoord = coord(41.242, -8.678, -50.0);
        LegDTO leg = leg(
                time("LPPR", "2026-05-14T09:00"),
                time("LEMD", "2026-05-14T10:15"),
                4200.0,
                List.of(segment(badCoord, coord(40.416, -3.703, 9500.0))));
        FlightPlanDTO dto = plan("regular", null, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("altitude must be positive")));
    }

    @Test
    void shouldRejectNegativeProfileAltitude() {
        FlightProfileDTO profile = new FlightProfileDTO(
                List.of(new ProfilePointDTO(new ValueUnitDTO(-100.0, "m"), 10.0, new ValueUnitDTO(200.0, "kt"), null)),
                null,
                null
        );
        LegDTO leg = new LegDTO(time("LPPR", "2026-05-14T09:00"), time("LEMD", "2026-05-14T10:15"), new ValueUnitDTO(4200.0, "kg"), profile, List.of(defaultSegment()));
        FlightPlanDTO dto = plan("regular", null, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("altitude must be positive")));
    }

    @Test
    void shouldRejectNegativeWidth() {
        FlightProfileDTO profile = new FlightProfileDTO(
                List.of(new ProfilePointDTO(new ValueUnitDTO(100.0, "m"), -10.0, new ValueUnitDTO(200.0, "kt"), null)),
                null,
                null
        );
        LegDTO leg = new LegDTO(time("LPPR", "2026-05-14T09:00"), time("LEMD", "2026-05-14T10:15"), new ValueUnitDTO(4200.0, "kg"), profile, List.of(defaultSegment()));
        FlightPlanDTO dto = plan("regular", null, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("width must be positive")));
    }

    @Test
    void shouldRejectNegativeSpeed() {
        FlightProfileDTO profile = new FlightProfileDTO(
                null,
                null,
                new ProfileSpeedDTO(new ValueUnitDTO(-500.0, "kt"))
        );
        LegDTO leg = new LegDTO(time("LPPR", "2026-05-14T09:00"), time("LEMD", "2026-05-14T10:15"), new ValueUnitDTO(4200.0, "kg"), profile, List.of(defaultSegment()));
        FlightPlanDTO dto = plan("regular", null, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("speed must be positive")));
    }

    @Test
    void shouldRejectInvalidCalendarDate() {
        LegDTO leg = defaultLeg("LPPR", "2026-02-29T09:00", "LEMD", "2026-03-01T10:15");
        RouteDTO route = new RouteDTO("TP123", time("LPPR", "2026-02-29T09:00"), time("LEMD", "2026-03-01T10:15"));
        FlightPlanDTO dto = plan("regular", route, List.of(leg));

        ValidationResult result = validator.validate(dto);
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("invalid date format or calendar value")));
    }
}
