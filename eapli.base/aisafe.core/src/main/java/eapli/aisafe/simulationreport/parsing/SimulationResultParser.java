package eapli.aisafe.simulationreport.parsing;

import eapli.aisafe.simulationreport.DTO.SimulationDataDTO;
import eapli.aisafe.simulationreport.domain.*;
import eapli.aisafe.simulationreport.exception.SimulationParseException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.*;

public class SimulationResultParser {

    private static final String SEC_VALIDATION  = "FINAL VALIDATION RESULT";
    private static final String SEC_STATUSES    = "INDIVIDUAL FLIGHT EXECUTION STATUSES";
    private static final String SEC_VIOLATIONS  = "SAFETY VIOLATION EVENTS";
    private static final String SEC_TRAJECTORY  = "FLIGHT TRAJECTORY";

    private static final Pattern P_NUM_FLIGHTS  = Pattern.compile("Total number of flights:\\s*(\\d+)");
    private static final Pattern P_DECISION     = Pattern.compile("Result:\\s*(PASS|FAIL)");
    private static final Pattern P_FLIGHT_HDR   = Pattern.compile("Flight\\s*#\\d+\\s*\\[(\\d+)\\]:");
    private static final Pattern P_VIOLATION_HDR= Pattern.compile("Violation\\s*#\\d+\\s*:");
    private static final Pattern P_VIOLATION_DESC= Pattern.compile("\\[VIOLATION\\]\\s*(.+)");
    private static final Pattern P_INVOLVED_IDS = Pattern.compile("between\\s+(\\d+)\\s+and\\s+(\\d+)");
    private static final Pattern P_RADAR = Pattern.compile("\\[RADAR\\]\\s*Flight\\s*(\\d+)\\s*->\\s*Lat:\\s*([\\d.]+),\\s*Lon:\\s*(-?[\\d.]+),\\s*Alt:\\s*([\\d.]+)m\\s*\\(t=(\\d+)\\)\\s*@\\s*(\\d{2}:\\d{2})");

    private String readFile(File file) {
        try {
            return Files.readString(file.toPath());
        } catch (IOException e) {
            throw new SimulationParseException("Cannot read file: " + file.getName(), e);
        }
    }


    public FlightSimulationReport parse(File file) {
        String content = readFile(file);
        Map<String, String> sections = splitIntoSections(content);
        SimulationDataDTO data = extractData(content, sections);
        SimulationReportFactory factory = new SimulationReportFactory(data);
        return factory.build();
    }



    private SimulationDataDTO extractData(String fullContent, Map<String, String> sections) {
        DateAdded dateAdded        = new DateAdded(LocalDate.now());
        NumberOfFlights numFlights = parseNumberOfFlights(fullContent);
        SimulationDecision decision = parseDecision(sections.getOrDefault(SEC_VALIDATION, ""));

        // Only per-flight statuses — violations are already reflected in the status value
        List<ExecutionStatus> statuses = parseFlightStatuses(
                sections.getOrDefault(SEC_STATUSES, ""),
                sections.getOrDefault(SEC_VIOLATIONS, "")
        );

        Map<Position, Timestamp> traj = parseTrajectory(sections.getOrDefault(SEC_TRAJECTORY, ""));
        return new SimulationDataDTO(dateAdded, numFlights, statuses, traj, decision);
    }


    private NumberOfFlights parseNumberOfFlights(String content) {
        Matcher m = P_NUM_FLIGHTS.matcher(content);
        if (!m.find()) {
            throw new SimulationParseException("Missing 'Total number of flights' line");
        }
        return new NumberOfFlights(Integer.parseInt(m.group(1)));
    }

    private SimulationDecision parseDecision(String validationSection) {
        Matcher m = P_DECISION.matcher(validationSection);
        if (!m.find()) {
            throw new SimulationParseException("Missing 'Result' line in validation section");
        }
        return new SimulationDecision(m.group(1)); // "PASS" or "FAIL"
    }


    /**
     * Parses the INDIVIDUAL FLIGHT EXECUTION STATUSES section.
     * Each flight block becomes one ExecutionStatus with its own FlightID.
     * Status is either "SAFETY VIOLATION DETECTED" or "NO VIOLATIONS DETECTED".
     */
    private List<ExecutionStatus> parseFlightStatuses(
            String statusesSection, String violationsSection) {

        List<ExecutionStatus> statuses = new ArrayList<>();
        String[] blocks = statusesSection.split("(?=Flight\\s*#\\d+)");

        for (String block : blocks) {
            String trimmed = block.trim();
            if (trimmed.isEmpty()) continue;

            Matcher idMatcher = P_FLIGHT_HDR.matcher(trimmed);
            if (!idMatcher.find()) continue;
            String flightId = idMatcher.group(1);

            Matcher statusMatcher = Pattern.compile("Status:\\s*(.+)").matcher(trimmed);
            if (!statusMatcher.find()) continue;
            String rawStatus = statusMatcher.group(1).trim();

            // Trust the file's per-flight status directly — no inference needed
            String status = rawStatus.equalsIgnoreCase("SAFETY VIOLATION DETECTED")
                    ? "SAFETY VIOLATION DETECTED"
                    : "NO VIOLATIONS DETECTED";

            String description = "Flight " + flightId + ": " + rawStatus;
            statuses.add(new ExecutionStatus(status, description, List.of(new FlightID(Long.parseLong(flightId)))));
        }

        return statuses;
    }

    /**
     * Collects all flight IDs that appear in any violation event description.
     */
    private Set<String> extractViolatingFlightIds(String violationsSection) {
        Set<String> ids = new HashSet<>();
        if (violationsSection == null || violationsSection.isBlank()) return ids;

        Matcher m = P_VIOLATION_DESC.matcher(violationsSection);
        while (m.find()) {
            String desc = m.group(1);
            Matcher idMatcher = P_INVOLVED_IDS.matcher(desc);
            if (idMatcher.find()) {
                ids.add(idMatcher.group(1));
                ids.add(idMatcher.group(2));
            }
        }
        return ids;
    }

    private String buildFlightDescription(String block, String flightId, boolean hasViolation) {
        Matcher statusMatcher = Pattern.compile("Status:\\s*(.+)").matcher(block);
        String rawStatus = statusMatcher.find() ? statusMatcher.group(1).trim() : "unknown";
        return "Flight " + flightId + ": " + rawStatus;
    }

    /**
     * Parses the SAFETY VIOLATION EVENTS section.
     * Each violation block becomes one ExecutionStatus with status "SAFETY VIOLATION DETECTED".
     */
    private List<ExecutionStatus> parseViolations(String violationSection) {
        List<ExecutionStatus> statuses = new ArrayList<>();
        if (violationSection == null || violationSection.isBlank()) return statuses;

        String[] lines = violationSection.split("\\r?\\n");

        boolean insideViolation = false;
        String currentDesc = null;
        List<FlightID> currentFlights = null;

        for (String line : lines) {
            String trimmed = line.trim();

            if (P_VIOLATION_HDR.matcher(trimmed).matches()) {
                if (currentDesc != null) {
                    statuses.add(new ExecutionStatus("SAFETY VIOLATION DETECTED", currentDesc, currentFlights));
                }
                insideViolation = true;
                currentDesc = null;
                currentFlights = new ArrayList<>();
                continue;
            }

            if (insideViolation && currentDesc == null) {
                Matcher dm = P_VIOLATION_DESC.matcher(trimmed);
                if (dm.find()) {
                    currentDesc = dm.group(1).trim();
                    currentFlights = extractUniqueFlightIDs(currentDesc);
                }
            }
        }

        if (currentDesc != null) {
            statuses.add(new ExecutionStatus("SAFETY VIOLATION DETECTED", currentDesc, currentFlights));
        }

        return statuses;
    }

    /**
     * Extracts flight IDs from a violation description, deduplicating within
     * the same violation. Uses LinkedHashSet to keep insertion order stable.
     *
     *
     */
    private List<FlightID> extractUniqueFlightIDs(String description) {
        Set<String> seen = new LinkedHashSet<>();
        Matcher m = P_INVOLVED_IDS.matcher(description);
        if (m.find()) {
            seen.add(m.group(1));
            seen.add(m.group(2));
        }
        List<FlightID> result = new ArrayList<>();
        for (String id : seen) {
            result.add(new FlightID(Long.parseLong(id)));
        }
        return result;
    }

    /**
     * Parses the FLIGHT TRAJECTORY section.
     * Each [RADAR] line produces one Position → Timestamp entry.
     * If the same position appears for multiple flights, the last write wins
     * (Map semantics); adjust to a List<> if you need all duplicates.
     */
    private Map<Position, Timestamp> parseTrajectory(String trajectorySection) {
        Map<Position, Timestamp> trajectory = new LinkedHashMap<>();
        Matcher m = P_RADAR.matcher(trajectorySection);

        while (m.find()) {
            double lat   = Double.parseDouble(m.group(2));
            double lon   = Double.parseDouble(m.group(3));
            double alt   = Double.parseDouble(m.group(4));
            String epoch = m.group(5);
            String time  = m.group(6);


            String stamp = "(t=" + epoch + ") @ " + time;

            Position  position  = new Position(lat, lon, alt);
            Timestamp timestamp = new Timestamp(stamp);

            trajectory.putIfAbsent(position, timestamp);
        }

        return trajectory;
    }

    /**
     * Splits the report file into named sections.
     * Sections are bounded by lines of 70+ dashes; the section title sits
     * between the opening and closing dash-lines.
     *
     * Returns a map of  sectionTitle → body content (everything until the
     * next separator or end of file).
     */
    private Map<String, String> splitIntoSections(String content) {
        Map<String, String> sections = new LinkedHashMap<>();
        String[] lines = content.split("\\r?\\n");

        String currentTitle = "HEADER";
        StringBuilder body  = new StringBuilder();
        boolean expectTitle = false;

        for (String line : lines) {
            String trimmed = line.trim();

            boolean isSeparator = trimmed.matches("-{50,}") || trimmed.matches("={50,}");

            if (isSeparator) {
                if (expectTitle) {
                    expectTitle = false;
                } else {
                    if (body.length() > 0) {
                        sections.put(currentTitle, body.toString());
                        body = new StringBuilder();
                    }
                    expectTitle = true;
                }
            } else if (expectTitle && !trimmed.isEmpty()) {
                currentTitle = trimmed;
            } else if (!expectTitle) {
                body.append(line).append("\n");
            }
        }

        if (body.length() > 0) {
            sections.put(currentTitle, body.toString());
        }

        return sections;
    }

}
