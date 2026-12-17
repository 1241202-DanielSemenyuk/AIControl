package eapli.aisafe.simulationreport.parsing;

import eapli.aisafe.simulationreport.domain.*;
import eapli.aisafe.simulationreport.exception.SimulationParseException;
import eapli.aisafe.simulationreport.parsing.SimulationResultParser;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SimulationResultParserTest {

    private SimulationResultParser parser;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        parser = new SimulationResultParser();
    }

    private File createReportFile(String content) throws IOException {
        Path file = tempDir.resolve("report.txt");
        Files.writeString(file, content);
        return file.toFile();
    }

    private static final String VALID_REPORT =
            "===============================================================================\n" +
                    "                     SIMULATION REPORT (2026-05-26 17:14:46)\n" +
                    "===============================================================================\n" +
                    "Simulation area: Lat [41.0000, 42.0000] Lon [-8.0000, -3.0000]\n" +
                    "Total number of flights: 2\n" +
                    "Total safety violations: 1\n" +
                    "Simulation was ABORTED due to critical safety threshold being exceeded.\n" +
                    "\n" +
                    "-------------------------------------------------------------------------------\n" +
                    "  FINAL VALIDATION RESULT\n" +
                    "-------------------------------------------------------------------------------\n" +
                    "Result: FAIL\n" +
                    "Reason: 1 safety violation(s) detected.\n" +
                    "\n" +
                    "-------------------------------------------------------------------------------\n" +
                    "  INDIVIDUAL FLIGHT EXECUTION STATUSES\n" +
                    "-------------------------------------------------------------------------------\n" +
                    "Flight #1 [123496]:\n" +
                    "  Status: SAFETY VIOLATION DETECTED\n" +
                    "  [CONTROLLER] Process terminated normally with value 0.\n" +
                    "  Last known position: Lat=42.0000, Lon=-8.0100, Alt=9249.00m\n" +
                    "  Last known speed:    Vx=66.94, Vy=97.57, Vz=10.50\n" +
                    "  Total snapshots recorded: 3\n" +
                    "\n" +
                    "Flight #2 [789012]:\n" +                          // <-- different ID
                    "  Status: NO VIOLATIONS DETECTED\n" +
                    "  [CONTROLLER] Process terminated normally with value 0.\n" +
                    "  Last known position: Lat=42.0000, Lon=-8.0100, Alt=9249.00m\n" +
                    "  Last known speed:    Vx=66.94, Vy=97.57, Vz=10.50\n" +
                    "  Total snapshots recorded: 3\n" +
                    "\n" +
                    "-------------------------------------------------------------------------------\n" +
                    "  SAFETY VIOLATION EVENTS\n" +
                    "-------------------------------------------------------------------------------\n" +
                    "Violation #1:\n" +
                    "  [VIOLATION] Collision risk between 123496 and 789012 in instant 0!\n" +  // <-- both IDs
                    "  Timestamp: 1970-01-01 01:00:00 (epoch: 0)\n" +
                    "  123496 -> Position: Lat=41.2629, Lon=-8.6852, Alt=69.00m\n" +
                    "  789012 -> Position: Lat=41.2629, Lon=-8.6852, Alt=69.00m\n" +
                    "\n" +
                    "-------------------------------------------------------------------------------\n" +
                    "  FLIGHT TRAJECTORY\n" +
                    "-------------------------------------------------------------------------------\n" +
                    "Flight [123496] - 3 snapshots:\n" +
                    "  [RADAR] Flight 123496 -> Lat: 41.2629, Lon: -8.6852, Alt: 69.00m (t=0) @ 01:00\n" +
                    "  [RADAR] Flight 123496 -> Lat: 41.5027, Lon: -8.4656, Alt: 3669.00m (t=300) @ 01:05\n" +
                    "  [RADAR] Flight 123496 -> Lat: 42.0000, Lon: -8.0100, Alt: 9249.00m (t=600) @ 01:10\n" +
                    "\n" +
                    "===============================================================================\n" +
                    "                     END OF REPORT\n" +
                    "===============================================================================\n";


    private static final String PASS_REPORT =
            VALID_REPORT
                    .replace("Result: FAIL", "Result: PASS")
                    .replace("Total safety violations: 3", "Total safety violations: 0")
                    .replace(
                            "-------------------------------------------------------------------------------\n" +
                                    "  SAFETY VIOLATION EVENTS\n" +
                                    "-------------------------------------------------------------------------------\n" +
                                    "Violation #1:\n" +
                                    "  [VIOLATION] Collision risk between 123496 and 789012 in instant 0!\n" +
                                    "  Timestamp: 1970-01-01 01:00:00 (epoch: 0)\n" +
                                    "  123496 -> Position: Lat=41.2629, Lon=-8.6852, Alt=69.00m\n" +
                                    "  789012 -> Position: Lat=41.2629, Lon=-8.6852, Alt=69.00m\n",
                            "-------------------------------------------------------------------------------\n" +
                                    "  SAFETY VIOLATION EVENTS\n" +
                                    "-------------------------------------------------------------------------------\n"
                    );



    @Test
    @DisplayName("parse() - valid FAIL report returns correct numberOfFlights")
    void parse_validReport_correctNumberOfFlights() throws IOException {
        FlightSimulationReport report = parser.parse(createReportFile(VALID_REPORT));
        assertEquals(2, report.numberOfFlights().value());
    }

    @Test
    @DisplayName("parse() - valid FAIL report returns decision FAIL")
    void parse_validReport_decisionIsFail() throws IOException {
        FlightSimulationReport report = parser.parse(createReportFile(VALID_REPORT));
        assertEquals("FAIL", report.decision().value());
    }

    @Test
    @DisplayName("parse() - valid PASS report returns decision PASS")
    void parse_passReport_decisionIsPass() throws IOException {
        FlightSimulationReport report = parser.parse(createReportFile(PASS_REPORT));
        assertEquals("PASS", report.decision().value());
    }

    @Test
    @DisplayName("parse() - dateAdded is set to today")
    void parse_validReport_dateAddedIsToday() throws IOException {
        FlightSimulationReport report = parser.parse(createReportFile(VALID_REPORT));
        assertEquals(java.time.LocalDate.now(), report.dateAdded().date());
    }

    @Test
    @DisplayName("parse() - trajectory has correct number of entries")
    void parse_validReport_trajectorySize() throws IOException {
        FlightSimulationReport report = parser.parse(createReportFile(VALID_REPORT));
        assertEquals(3, report.trajectory().size());
    }

    @Test
    @DisplayName("parse() - trajectory timestamps are in correct format")
    void parse_validReport_trajectoryTimestampFormat() throws IOException {
        FlightSimulationReport report = parser.parse(createReportFile(VALID_REPORT));
        report.trajectory().values().forEach(ts ->
                assertTrue(ts.value().matches("\\(t=\\d+\\) @ \\d{2}:\\d{2}"),
                        "Timestamp not in expected format: " + ts.value())
        );
    }

    @Test
    @DisplayName("parse() - flight involved in violation gets SAFETY VIOLATION DETECTED status")
    void parse_validReport_violationContainsCorrectFlightIDs() throws IOException {
        FlightSimulationReport report = parser.parse(createReportFile(VALID_REPORT));




        ExecutionStatus violatingFlight = report.executionStatuses().stream()
                .filter(s -> s.status().equals("SAFETY VIOLATION DETECTED"))
                .filter(s -> s.involvedFlights().stream()
                        .anyMatch(f -> f.toString().equals("123496")))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No violation status found for flight 123496"));

        assertEquals("SAFETY VIOLATION DETECTED", violatingFlight.status());


        ExecutionStatus cleanFlight = report.executionStatuses().stream()
                .filter(s -> s.involvedFlights().stream()
                        .anyMatch(f -> f.toString().equals("789012")))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No status found for flight 789012"));

        assertEquals("NO VIOLATIONS DETECTED", cleanFlight.status());
    }

    @Test
    @DisplayName("parse() - flight with no violations gets NO VIOLATIONS DETECTED status")
    void parse_validReport_noViolationFlightStatus() throws IOException {
        FlightSimulationReport report = parser.parse(createReportFile(VALID_REPORT));



        boolean hasNoViolationStatus = report.executionStatuses().stream()
                .anyMatch(s -> s.status().equals("NO VIOLATIONS DETECTED"));

        assertTrue(hasNoViolationStatus);
    }



    @Test
    @DisplayName("parse() - no violations section produces no violation statuses")
    void parse_passReport_noViolationStatuses() throws IOException {
        FlightSimulationReport report = parser.parse(createReportFile(PASS_REPORT));

        boolean hasViolation = report.executionStatuses().stream()
                .anyMatch(s -> s.status().equals("SAFETY VIOLATION DETECTED")
                        && s.description().contains("Collision risk"));

        assertFalse(hasViolation);
    }

    @Test
    @DisplayName("parse() - violation description does not include 'instant N' as a flight ID")
    void parse_violation_instantNumberNotParsedAsFlightID() throws IOException {
        FlightSimulationReport report = parser.parse(createReportFile(VALID_REPORT));

        report.executionStatuses().stream()
                .filter(s -> s.description().contains("Collision risk"))
                .forEach(s -> s.involvedFlights().forEach(fid ->
                        assertNotEquals("0", fid.toString(),
                                "Epoch/instant number should not be parsed as a FlightID")
                ));
    }

    @Test
    @DisplayName("parse() - missing 'Total number of flights' throws SimulationParseException")
    void parse_missingNumberOfFlights_throwsException() throws IOException {
        String broken = VALID_REPORT.replace("Total number of flights: 2\n", "");
        assertThrows(SimulationParseException.class,
                () -> parser.parse(createReportFile(broken)));
    }

    @Test
    @DisplayName("parse() - missing 'Result' line throws SimulationParseException")
    void parse_missingResultLine_throwsException() throws IOException {
        String broken = VALID_REPORT.replace("Result: FAIL\n", "");
        assertThrows(SimulationParseException.class,
                () -> parser.parse(createReportFile(broken)));
    }

    @Test
    @DisplayName("parse() - unreadable file throws SimulationParseException")
    void parse_unreadableFile_throwsException() {
        File ghost = new File("/nonexistent/path/report.txt");
        assertThrows(SimulationParseException.class,
                () -> parser.parse(ghost));
    }
}