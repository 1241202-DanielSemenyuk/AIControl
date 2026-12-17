package eapli.aisafe.flight.imports.visitor;

import eapli.aisafe.flight.imports.dto.*;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.junit.jupiter.api.Test;
import output.FlightLexer;
import output.FlightParser_JSON;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class JsonFlightPlanImportVisitorTest {

    private FlightPlanDTO parseJSON() throws IOException {
        CharStream input = CharStreams.fromFileName("DSL/demo/valid_plan.flight");
        FlightLexer lexer = new FlightLexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        FlightParser_JSON parser = new FlightParser_JSON(tokens);
        FlightParser_JSON.ProgContext tree = parser.prog();

        JsonFlightPlanImportVisitor visitor = new JsonFlightPlanImportVisitor();
        FlightPlanDTO dto = (FlightPlanDTO) visitor.visit(tree.flight(0));
        assertNotNull(dto);
        return dto;
    }

    @Test
    void shouldImportFlightPlanCorrectly() throws Exception {
        FlightPlanDTO dto = parseJSON();

        // Flight Basic Info
        assertEquals("TP1234", dto.flightDesignator);
        assertEquals("regular", dto.type);

        // Route info
        assertNotNull(dto.route);
        assertEquals("AA123", dto.route.routeCode);

        // Route Departure
        assertNotNull(dto.route.departure);
        assertEquals("OPO", dto.route.departure.airport);
        assertEquals("2026-05-14 07:15", dto.route.departure.date);
        assertEquals("UTC", dto.route.departure.timeZone);
        assertEquals("+1", dto.route.departure.timezoneOffset);

        // Route Arrival
        assertNotNull(dto.route.arrival);
        assertEquals("MAD", dto.route.arrival.airport);
        assertEquals("2026-05-14 09:15", dto.route.arrival.date);
        assertEquals("UTC", dto.route.arrival.timeZone);
        assertEquals("+2", dto.route.arrival.timezoneOffset);

        // Legs
        assertNotNull(dto.legs);
        assertEquals(1, dto.legs.size());

        LegDTO leg = dto.legs.get(0);
        assertNotNull(leg);

        // Leg Departure
        assertNotNull(leg.departure);
        assertEquals("OPO", leg.departure.airport);
        assertEquals("2026-05-14 08:00", leg.departure.date);
        assertEquals("UTC", leg.departure.timeZone);
        assertEquals("+1", leg.departure.timezoneOffset);

        // Leg Arrival
        assertNotNull(leg.arrival);
        assertEquals("MAD", leg.arrival.airport);
        assertEquals("2026-05-14 09:15", leg.arrival.date);
        assertEquals("UTC", leg.arrival.timeZone);
        assertEquals("+2", leg.arrival.timezoneOffset);

        // Fuel
        assertNotNull(leg.fuel);
        assertEquals(4200.0, leg.fuel.value);
        assertEquals("kg", leg.fuel.unit);

        // Flight Profile
        assertNotNull(leg.flightProfile);

        // Climb Profile
        assertNotNull(leg.flightProfile.climb);
        assertEquals(1, leg.flightProfile.climb.size());
        ProfilePointDTO climbPoint = leg.flightProfile.climb.get(0);
        assertEquals(0.0, climbPoint.altitude.value);
        assertEquals("m", climbPoint.altitude.unit);
        assertEquals(100.0, climbPoint.width);
        assertEquals(210.0, climbPoint.speed.value);
        assertEquals("Knots", climbPoint.speed.unit);
        assertEquals(12.0, climbPoint.rate.value);
        assertEquals("m/s", climbPoint.rate.unit);

        // Descend Profile
        assertNotNull(leg.flightProfile.descend);
        assertEquals(1, leg.flightProfile.descend.size());
        ProfilePointDTO descendPoint = leg.flightProfile.descend.get(0);
        assertEquals(0.0, descendPoint.altitude.value);
        assertEquals("m", descendPoint.altitude.unit);
        assertEquals(100.0, descendPoint.width);
        assertEquals(140.0, descendPoint.speed.value);
        assertEquals("Knots", descendPoint.speed.unit);
        assertEquals(-5.0, descendPoint.rate.value);
        assertEquals("m/s", descendPoint.rate.unit);

        // Cruise Speed
        assertNotNull(leg.flightProfile.cruise);
        assertEquals(460.0, leg.flightProfile.cruise.speed.value);
        assertEquals("Knots", leg.flightProfile.cruise.speed.unit);

        // Segments
        assertNotNull(leg.segments);
        assertEquals(1, leg.segments.size());
        SegmentDTO segment = leg.segments.get(0);
        assertEquals("climb", segment.mode);

        // Start Node
        assertNotNull(segment.start);
        assertEquals(41.262891, segment.start.latitude);
        assertEquals(-8.68522, segment.start.longitude);
        assertEquals(69.0, segment.start.altitude.value);
        assertEquals("m", segment.start.altitude.unit);

        // End Node
        assertNotNull(segment.end);
        assertEquals(42.0, segment.end.latitude);
        assertEquals(-8.01, segment.end.longitude);
        assertEquals(9249.0, segment.end.altitude.value);
        assertEquals("m", segment.end.altitude.unit);
    }
}
