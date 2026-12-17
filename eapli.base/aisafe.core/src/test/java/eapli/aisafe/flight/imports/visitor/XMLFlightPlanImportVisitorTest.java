package eapli.aisafe.flight.imports.visitor;

import eapli.aisafe.flight.imports.dto.*;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.junit.jupiter.api.Test;
import output.FlightLexer;
import output.FlightParser_XML;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class XMLFlightPlanImportVisitorTest {

    private FlightPlanDTO parseXML() throws IOException {

        CharStream input =
                CharStreams.fromFileName(
                        "DSL/Flight_Plan_v0c.xml");

        FlightLexer lexer =
                new FlightLexer(input);

        CommonTokenStream tokens =
                new CommonTokenStream(lexer);

        FlightParser_XML parser =
                new FlightParser_XML(tokens);

        FlightParser_XML.ProgContext tree =
                parser.prog();

        XMLFlightPlanImportVisitor visitor =
                new XMLFlightPlanImportVisitor();

        FlightPlanDTO dto =
                (FlightPlanDTO)
                        visitor.visit(tree.flight());

        assertNotNull(dto);

        return dto;
    }

    @Test
    void shouldImportFlightPlan() throws Exception {

        CharStream input =
                CharStreams.fromFileName(
                        "DSL/Flight_Plan_v0c.xml");

        FlightLexer lexer =
                new FlightLexer(input);

        CommonTokenStream tokens =
                new CommonTokenStream(lexer);

        FlightParser_XML parser =
                new FlightParser_XML(tokens);

        FlightParser_XML.ProgContext tree =
                parser.prog();

        XMLFlightPlanImportVisitor visitor =
                new XMLFlightPlanImportVisitor();

        FlightPlanDTO dto =
                (FlightPlanDTO)
                        visitor.visit(tree.flight());

        assertNotNull(dto);
    }
    @Test
    void shouldParseXML() throws Exception {

        FlightPlanDTO dto = parseXML();

        assertNotNull(dto);
    }

    @Test
    void shouldReadFlightBasicInfo() throws Exception {

        FlightPlanDTO dto = parseXML();

        assertEquals(
                "TP1234",
                dto.flightDesignator
        );

        assertEquals(
                "regular",
                dto.type
        );
    }

    @Test
    void shouldReadRoute() throws Exception {

        FlightPlanDTO dto = parseXML();

        RouteDTO route = dto.route;

        assertEquals(
                "AA123",
                route.routeCode
        );

        assertEquals(
                "OPO",
                route.departure.airport
        );

        assertEquals(
                "MAD",
                route.arrival.airport
        );
    }

    @Test
    void shouldReadRouteTimes() throws Exception {

        FlightPlanDTO dto = parseXML();

        assertEquals(
                "2026-05-14T07:15",
                dto.route.departure.date
        );

        assertEquals(
                "UTC",
                dto.route.departure.timeZone
        );

        assertEquals(
                "+1",
                dto.route.departure.timezoneOffset
        );

        assertEquals(
                "2026-05-14T09:15",
                dto.route.arrival.date
        );

        assertEquals(
                "+2",
                dto.route.arrival.timezoneOffset
        );
    }

    @Test
    void shouldReadLegs() throws Exception {

        FlightPlanDTO dto = parseXML();

        assertEquals(
                1,
                dto.legs.size()
        );
    }

    @Test
    void shouldReadFuel() throws Exception {

        FlightPlanDTO dto = parseXML();

        LegDTO leg =
                dto.legs.get(0);

        assertEquals(
                4200.0,
                leg.fuel.value
        );

        assertEquals(
                "kg",
                leg.fuel.unit
        );
    }

    @Test
    void shouldReadClimbProfile() throws Exception {

        FlightPlanDTO dto = parseXML();

        ProfilePointDTO point =
                dto.legs.get(0)
                        .flightProfile
                        .climb
                        .get(0);

        assertEquals(
                100.0,
                point.width
        );

        assertEquals(
                210.0,
                point.speed.value
        );

        assertEquals(
                "Knots",
                point.speed.unit
        );

        assertEquals(
                12.0,
                point.rate.value
        );
    }

    @Test
    void shouldReadDescendProfile() throws Exception {

        FlightPlanDTO dto = parseXML();

        ProfilePointDTO point =
                dto.legs.get(0)
                        .flightProfile
                        .descend
                        .get(0);

        assertEquals(
                140.0,
                point.speed.value
        );

        assertEquals(
                -5.0,
                point.rate.value
        );

        assertEquals(
                "m/s",
                point.rate.unit
        );
    }

    @Test
    void shouldReadCruiseSpeed() throws Exception {

        FlightPlanDTO dto = parseXML();

        assertEquals(
                460.0,
                dto.legs.get(0)
                        .flightProfile
                        .cruise
                        .speed
                        .value
        );

        assertEquals(
                "Knots",
                dto.legs.get(0)
                        .flightProfile
                        .cruise
                        .speed
                        .unit
        );
    }

    @Test
    void shouldReadSegments() throws Exception {

        FlightPlanDTO dto = parseXML();

        assertEquals(
                1,
                dto.legs.get(0)
                        .segments
                        .size()
        );
    }

    @Test
    void shouldReadSegmentMode() throws Exception {

        FlightPlanDTO dto = parseXML();

        SegmentDTO segment =
                dto.legs.get(0)
                        .segments
                        .get(0);

        assertEquals(
                "climb",
                segment.mode
        );
    }

    @Test
    void shouldReadCoordinates() throws Exception {

        FlightPlanDTO dto = parseXML();

        SegmentDTO segment =
                dto.legs.get(0)
                        .segments
                        .get(0);

        assertEquals(
                41.262891,
                segment.start.latitude
        );

        assertEquals(
                -8.68522,
                segment.start.longitude
        );

        assertEquals(
                69.0,
                segment.start.altitude.value
        );

        assertEquals(
                "m",
                segment.start.altitude.unit
        );
    }

    @Test
    void shouldReadEndCoordinates() throws Exception {

        FlightPlanDTO dto = parseXML();

        SegmentDTO segment =
                dto.legs.get(0)
                        .segments
                        .get(0);

        assertEquals(
                42.0,
                segment.end.latitude
        );

        assertEquals(
                -8.01,
                segment.end.longitude
        );

        assertEquals(
                9249.0,
                segment.end.altitude.value
        );

        assertEquals(
                "m",
                segment.end.altitude.unit
        );
    }

    @Test
    void shouldImportFlightPlanCorrectly() throws Exception {

        FlightPlanDTO dto = parseXML();

        assertNotNull(dto);

        // Flight
        assertEquals("TP1234", dto.flightDesignator);
        assertEquals("regular", dto.type);

        // Route
        assertEquals("AA123", dto.route.routeCode);

        assertEquals("OPO", dto.route.departure.airport);
        assertEquals("MAD", dto.route.arrival.airport);

        assertEquals(
                "2026-05-14T07:15",
                dto.route.departure.date
        );

        assertEquals(
                "2026-05-14T09:15",
                dto.route.arrival.date
        );

        // Legs
        assertEquals(1, dto.legs.size());

        LegDTO leg = dto.legs.get(0);

        // Fuel
        assertEquals(4200.0, leg.fuel.value);
        assertEquals("kg", leg.fuel.unit);

        // Flight Profile
        assertNotNull(leg.flightProfile);

        assertEquals(1, leg.flightProfile.climb.size());
        assertEquals(1, leg.flightProfile.descend.size());

        // Climb Point
        ProfilePointDTO climbPoint =
                leg.flightProfile.climb.get(0);

        assertEquals(100.0, climbPoint.width);
        assertEquals(210.0, climbPoint.speed.value);
        assertEquals("Knots", climbPoint.speed.unit);
        assertEquals(12.0, climbPoint.rate.value);
        assertEquals("m/s", climbPoint.rate.unit);

        // Descend Point
        ProfilePointDTO descendPoint =
                leg.flightProfile.descend.get(0);

        assertEquals(140.0, descendPoint.speed.value);
        assertEquals(-5.0, descendPoint.rate.value);
        assertEquals("m/s", descendPoint.rate.unit);

        // Cruise
        assertEquals(
                460.0,
                leg.flightProfile.cruise.speed.value
        );

        assertEquals(
                "Knots",
                leg.flightProfile.cruise.speed.unit
        );

        // Segments
        assertEquals(1, leg.segments.size());

        SegmentDTO segment =
                leg.segments.get(0);

        assertEquals(
                "climb",
                segment.mode
        );

        // Start Coordinate
        assertEquals(
                41.262891,
                segment.start.latitude
        );

        assertEquals(
                -8.68522,
                segment.start.longitude
        );

        assertEquals(
                69.0,
                segment.start.altitude.value
        );

        assertEquals(
                "m",
                segment.start.altitude.unit
        );

        // End Coordinate
        assertEquals(
                42.0,
                segment.end.latitude
        );

        assertEquals(
                -8.01,
                segment.end.longitude
        );

        assertEquals(
                9249.0,
                segment.end.altitude.value
        );

        assertEquals(
                "m",
                segment.end.altitude.unit
        );
    }
}
