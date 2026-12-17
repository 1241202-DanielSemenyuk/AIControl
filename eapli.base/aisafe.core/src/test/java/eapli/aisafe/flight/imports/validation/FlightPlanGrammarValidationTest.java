package eapli.aisafe.flight.imports.validation;

import eapli.aisafe.flight.application.FlightErrorListener;
import eapli.aisafe.flight.parser.FlightPlanParser;
import eapli.aisafe.flight.parser.ParseResult;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.junit.Test;
import output.FlightLexer;

import output.FlightParser_JSON;
import output.FlightParser_XML;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FlightPlanGrammarValidationTest {

    @Test
    public void shouldRejectJsonWithBrokenStructure() {
        // Arrange
        final String content = """
                {
                  \"FlightDesignator\": TP1234,
                  \"Type\": regular,
                  \"Route\": {
                    \"RouteCode\": TP123,
                    \"Departure\": { \"Airport\": OPO, \"Time\": { \"Date\": 2026-05-14T09:00, \"TimeZone\": UTC, \"TimezoneOffset\": +1 } },
                    \"Arrival\": { \"Airport\": MAD, \"Time\": { \"Date\": 2026-05-14T10:15, \"TimeZone\": UTC, \"TimezoneOffset\": +2 } }
                  },
                  \"Leg\": [
                    {
                      \"Departure\": { \"Airport\": OPO, \"Time\": { \"Date\": 2026-05-14T09:00, \"TimeZone\": UTC, \"TimezoneOffset\": +1 } },
                      \"Arrival\": { \"Airport\": MAD, \"Time\": { \"Date\": 2026-05-14T10:15, \"TimeZone\": UTC, \"TimezoneOffset\": +2 } },
                      \"Fuel\": { \"Quantity\": 4200, \"Unit\": kg },
                      \"Segments\": []
                """;

        // Act
        final ParseResult<FlightParser_JSON.ProgContext> result = parseJson(content);

        // Assert
        assertTrue(result.hasErrors());
        assertTrue(result.errors().stream().anyMatch(error -> error.contains("Syntax Error")));
    }

    @Test
    public void shouldRejectJsonWithInvalidFlightType() {
        // Arrange
        final String content = """
                {
                  "FlightDesignator": TP1234,
                  "Type": scheduled,
                  "Route": {
                    "RouteCode": TP123,
                    "Departure": { "Airport": OPO, "Time": { "Date": 2026-05-14T09:00, "TimeZone": UTC, "TimezoneOffset": +1 } },
                    "Arrival": { "Airport": MAD, "Time": { "Date": 2026-05-14T10:15, "TimeZone": UTC, "TimezoneOffset": +2 } }
                  },
                  "Leg": [
                    {
                      "Departure": { "Airport": OPO, "Time": { "Date": 2026-05-14T09:00, "TimeZone": UTC, "TimezoneOffset": +1 } },
                      "Arrival": { "Airport": MAD, "Time": { "Date": 2026-05-14T10:15, "TimeZone": UTC, "TimezoneOffset": +2 } },
                      "Fuel": { "Quantity": 4200, "Unit": kg },
                      "Segments": [
                        {
                          "Mode": cruise,
                          "Start": { "Latitude": 41.242, "Longitude": -8.678, "Altitude": { "Quantity": 50, "Unit": m } },
                          "End": { "Latitude": 40.416, "Longitude": -3.703, "Altitude": { "Quantity": 9500, "Unit": m } }
                        }
                      ]
                    }
                  ]
                }
                """;

        // Act
        final ParseResult<FlightParser_JSON.ProgContext> result = parseJson(content);

        // Assert
        assertTrue(result.hasErrors());
    }

    @Test
    public void shouldRejectJsonWithInvalidAirportCode() {
        // Arrange
        final String content = """
                {
                  "FlightDesignator": TP1234,
                  "Type": regular,
                  "Route": {
                    "RouteCode": TP123,
                    "Departure": { "Airport": OP, "Time": { "Date": 2026-05-14T09:00, "TimeZone": UTC, "TimezoneOffset": +1 } },
                    "Arrival": { "Airport": MAD, "Time": { "Date": 2026-05-14T10:15, "TimeZone": UTC, "TimezoneOffset": +2 } }
                  },
                  "Leg": [
                    {
                      "Departure": { "Airport": OP, "Time": { "Date": 2026-05-14T09:00, "TimeZone": UTC, "TimezoneOffset": +1 } },
                      "Arrival": { "Airport": MAD, "Time": { "Date": 2026-05-14T10:15, "TimeZone": UTC, "TimezoneOffset": +2 } },
                      "Fuel": { "Quantity": 4200, "Unit": kg },
                      "Segments": [
                        {
                          "Mode": cruise,
                          "Start": { "Latitude": 41.242, "Longitude": -8.678, "Altitude": { "Quantity": 50, "Unit": m } },
                          "End": { "Latitude": 40.416, "Longitude": -3.703, "Altitude": { "Quantity": 9500, "Unit": m } }
                        }
                      ]
                    }
                  ]
                }
                """;

        // Act
        final ParseResult<FlightParser_JSON.ProgContext> result = parseJson(content);

        // Assert
        assertTrue(result.hasErrors());
    }

    @Test
    public void shouldRejectJsonWithMissingDeparture() {
        // Arrange
        final String content = """
                {
                  "FlightDesignator": TP1234,
                  "Type": regular,
                  "Route": {
                    "RouteCode": TP123,
                    "Departure": { "Airport": OPO, "Time": { "Date": 2026-05-14T09:00, "TimeZone": UTC, "TimezoneOffset": +1 } },
                    "Arrival": { "Airport": MAD, "Time": { "Date": 2026-05-14T10:15, "TimeZone": UTC, "TimezoneOffset": +2 } }
                  },
                  "Leg": [
                    {
                      "Arrival": { "Airport": MAD, "Time": { "Date": 2026-05-14T10:15, "TimeZone": UTC, "TimezoneOffset": +2 } },
                      "Fuel": { "Quantity": 4200, "Unit": kg },
                      "Segments": [
                        {
                          "Mode": cruise,
                          "Start": { "Latitude": 41.242, "Longitude": -8.678, "Altitude": { "Quantity": 50, "Unit": m } },
                          "End": { "Latitude": 40.416, "Longitude": -3.703, "Altitude": { "Quantity": 9500, "Unit": m } }
                        }
                      ]
                    }
                  ]
                }
                """;

        // Act
        final ParseResult<FlightParser_JSON.ProgContext> result = parseJson(content);

        // Assert
        assertTrue(result.hasErrors());
    }

    @Test
    public void shouldRejectJsonWithMissingFuel() {
        // Arrange
        final String content = """
                {
                  "FlightDesignator": TP1234,
                  "Type": regular,
                  "Route": {
                    "RouteCode": TP123,
                    "Departure": { "Airport": OPO, "Time": { "Date": 2026-05-14T09:00, "TimeZone": UTC, "TimezoneOffset": +1 } },
                    "Arrival": { "Airport": MAD, "Time": { "Date": 2026-05-14T10:15, "TimeZone": UTC, "TimezoneOffset": +2 } }
                  },
                  "Leg": [
                    {
                      "Departure": { "Airport": OPO, "Time": { "Date": 2026-05-14T09:00, "TimeZone": UTC, "TimezoneOffset": +1 } },
                      "Arrival": { "Airport": MAD, "Time": { "Date": 2026-05-14T10:15, "TimeZone": UTC, "TimezoneOffset": +2 } },
                      "Segments": [
                        {
                          "Mode": cruise,
                          "Start": { "Latitude": 41.242, "Longitude": -8.678, "Altitude": { "Quantity": 50, "Unit": m } },
                          "End": { "Latitude": 40.416, "Longitude": -3.703, "Altitude": { "Quantity": 9500, "Unit": m } }
                        }
                      ]
                    }
                  ]
                }
                """;

        // Act
        final ParseResult<FlightParser_JSON.ProgContext> result = parseJson(content);

        // Assert
        assertTrue(result.hasErrors());
    }


    @Test
    public void shouldRejectXmlWithInvalidFlightType() {
        // Arrange
        final String content = """
                <Flight>
                    <FlightDesignator>TP1234</FlightDesignator>
                    <Type>scheduled</Type>
                    <Route>
                        <RouteCode>TP123</RouteCode>
                        <Departure><Airport>OPO</Airport><Time><Date>2026-05-14T09:00</Date><TimeZone>UTC</TimeZone><TimezoneOffset>+1</TimezoneOffset></Time></Departure>
                        <Arrival><Airport>MAD</Airport><Time><Date>2026-05-14T10:15</Date><TimeZone>UTC</TimeZone><TimezoneOffset>+2</TimezoneOffset></Time></Arrival>
                    </Route>
                    <Legs>
                        <Leg>
                            <Departure><Airport>OPO</Airport><Time><Date>2026-05-14T09:00</Date><TimeZone>UTC</TimeZone><TimezoneOffset>+1</TimezoneOffset></Time></Departure>
                            <Arrival><Airport>MAD</Airport><Time><Date>2026-05-14T10:15</Date><TimeZone>UTC</TimeZone><TimezoneOffset>+2</TimezoneOffset></Time></Arrival>
                            <Fuel><Quantity>4200</Quantity><Unit>kg</Unit></Fuel>
                            <Segments>
                                <Segment>
                                    <Mode>cruise</Mode>
                                    <Start><Latitude>41.242</Latitude><Longitude>-8.678</Longitude><Altitude><Quantity>50</Quantity><Unit>m</Unit></Altitude></Start>
                                    <End><Latitude>40.416</Latitude><Longitude>-3.703</Longitude><Altitude><Quantity>9500</Quantity><Unit>m</Unit></Altitude></End>
                                </Segment>
                            </Segments>
                        </Leg>
                    </Legs>
                </Flight>
                """;

        // Act
        final ParseResult<FlightParser_XML.ProgContext> result = parseXml(content);

        // Assert
        assertTrue(result.hasErrors());
    }

    @Test
    public void shouldRejectXmlWithMissingFlightDesignator() {
        // Arrange
        final String content = """
                <Flight>
                    <Type>scheduled</Type>
                    <Route>
                        <RouteCode>TP123</RouteCode>
                        <Departure><Airport>OPO</Airport><Time><Date>2026-05-14T09:00</Date><TimeZone>UTC</TimeZone><TimezoneOffset>+1</TimezoneOffset></Time></Departure>
                        <Arrival><Airport>MAD</Airport><Time><Date>2026-05-14T10:15</Date><TimeZone>UTC</TimeZone><TimezoneOffset>+2</TimezoneOffset></Time></Arrival>
                    </Route>
                    <Legs>
                        <Leg>
                            <Departure><Airport>OPO</Airport><Time><Date>2026-05-14T09:00</Date><TimeZone>UTC</TimeZone><TimezoneOffset>+1</TimezoneOffset></Time></Departure>
                            <Arrival><Airport>MAD</Airport><Time><Date>2026-05-14T10:15</Date><TimeZone>UTC</TimeZone><TimezoneOffset>+2</TimezoneOffset></Time></Arrival>
                            <Fuel><Quantity>4200</Quantity><Unit>kg</Unit></Fuel>
                            <Segments>
                                <Segment>
                                    <Mode>cruise</Mode>
                                    <Start><Latitude>41.242</Latitude><Longitude>-8.678</Longitude><Altitude><Quantity>50</Quantity><Unit>m</Unit></Altitude></Start>
                                    <End><Latitude>40.416</Latitude><Longitude>-3.703</Longitude><Altitude><Quantity>9500</Quantity><Unit>m</Unit></Altitude></End>
                                </Segment>
                            </Segments>
                        </Leg>
                    </Legs>
                </Flight>
                """;

        // Act
        final ParseResult<FlightParser_XML.ProgContext> result = parseXml(content);

        // Assert
        assertTrue(result.hasErrors());
    }

    @Test
    public void shouldRejectXmlWithMissingArrival() {
        // Arrange
        final String content = """
                <Flight>
                    <FlightDesignator>TP1234</FlightDesignator>
                    <Type>regular</Type>
                    <Route>
                        <RouteCode>TP123</RouteCode>
                        <Departure><Airport>OPO</Airport><Time><Date>2026-05-14T09:00</Date><TimeZone>UTC</TimeZone><TimezoneOffset>+1</TimezoneOffset></Time></Departure>
                        <Arrival><Airport>MAD</Airport><Time><Date>2026-05-14T10:15</Date><TimeZone>UTC</TimeZone><TimezoneOffset>+2</TimezoneOffset></Time></Arrival>
                    </Route>
                    <Legs>
                        <Leg>
                            <Departure><Airport>OPO</Airport><Time><Date>2026-05-14T09:00</Date><TimeZone>UTC</TimeZone><TimezoneOffset>+1</TimezoneOffset></Time></Departure>
                            <Fuel><Quantity>4200</Quantity><Unit>kg</Unit></Fuel>
                            <Segments>
                                <Segment>
                                    <Mode>cruise</Mode>
                                    <Start><Latitude>41.242</Latitude><Longitude>-8.678</Longitude><Altitude><Quantity>50</Quantity><Unit>m</Unit></Altitude></Start>
                                    <End><Latitude>40.416</Latitude><Longitude>-3.703</Longitude><Altitude><Quantity>9500</Quantity><Unit>m</Unit></Altitude></End>
                                </Segment>
                            </Segments>
                        </Leg>
                    </Legs>
                </Flight>
                """;

        // Act
        final ParseResult<FlightParser_XML.ProgContext> result = parseXml(content);

        // Assert
        assertTrue(result.hasErrors());
    }



    @Test
    public void shouldReportExactLineAndColumnForLexicalErrorInJson() {
        // Arrange
        final String content = """
                {
                  "ID": "TP1234",
                  "Type": #regular,
                  "Route": {}
                }
                """;

        // Act
        final ParseResult<FlightParser_JSON.ProgContext> result = parseJson(content);

        // Assert
        assertTrue(result.hasErrors());
        String expectedError = "[Lexical Error] at line 3:10";
        assertTrue("Expected error message to contain: " + expectedError,
                result.errors().stream().anyMatch(error -> error.contains(expectedError)));
    }

    @Test
    public void shouldReportExactLineAndColumnForSyntaxErrorInJson() {
        // Arrange
        final String content = """
                {
                  "ID" "TP1234",
                  "Type": "regular"
                }
                """;

        // Act
        final ParseResult<FlightParser_JSON.ProgContext> result = parseJson(content);

        // Assert
        assertTrue(result.hasErrors());
        String expectedError = "[Syntax Error] at line 2:7";
        assertTrue("Expected error message to contain: " + expectedError + ", but got: " + result.errors(),
                result.errors().stream().anyMatch(error -> error.contains(expectedError)));
    }



    private ParseResult<FlightParser_JSON.ProgContext> parseJson(final String content) {
        final FlightErrorListener errorListener = new FlightErrorListener();
        final FlightLexer lexer = new FlightLexer(CharStreams.fromString(content));
        lexer.removeErrorListeners();
        lexer.addErrorListener(errorListener);

        final FlightParser_JSON parser = new FlightParser_JSON(new CommonTokenStream(lexer));
        return new FlightPlanParser<FlightParser_JSON, FlightParser_JSON.ProgContext>(parser, errorListener).parse(parser::prog);
    }

    private ParseResult<FlightParser_XML.ProgContext> parseXml(final String content) {
        final FlightErrorListener errorListener = new FlightErrorListener();
        final FlightLexer lexer = new FlightLexer(CharStreams.fromString(content));
        lexer.removeErrorListeners();
        lexer.addErrorListener(errorListener);

        final FlightParser_XML parser = new FlightParser_XML(new CommonTokenStream(lexer));
        return new FlightPlanParser<FlightParser_XML, FlightParser_XML.ProgContext>(parser, errorListener).parse(parser::prog);
    }



    private Path locateResourceRoot() {
        final String[] candidates = {
                "../resources/flight_plan_testset",
                "../../resources/flight_plan_testset",
                "resources/flight_plan_testset"
        };

        for (final String candidate : candidates) {
            final Path path = Paths.get(candidate);
            if (Files.exists(path)) {
                return path;
            }
        }

        throw new IllegalStateException("Could not locate resources/flight_plan_testset from test working directory");
    }
}
