package eapli.aisafe.simulationreport.parsing;

import eapli.aisafe.simulationreport.domain.FlightSimulationReport;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

public class FileHandler {

    private static final String PENDING_DIRECTORY = "simulator";
    private static final String OUTPUT_DIRECTORY  = "simulationReports";

    /**
     * Lists all .txt report files waiting to be processed.
     */
    public List<File> listPendingFiles() {
        File dir = new File(PENDING_DIRECTORY);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".txt"));

        if (files == null || files.length == 0) {
            return List.of();
        }

        return Arrays.asList(files);
    }

    /**
     * Generates a summary .txt file from the list of persisted reports.
     *
     * @return the file path of the generated summary
     */
    public String createSummaryFile(List<FlightSimulationReport> reports) {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        String fileName = "summary_" + timestamp + ".txt";
        Path outputPath = Paths.get(OUTPUT_DIRECTORY, fileName);

        try {
            Files.createDirectories(outputPath.getParent());
            Files.writeString(outputPath, buildSummaryContent(reports));
        } catch (IOException e) {
            throw new RuntimeException("Failed to write summary file: " + fileName, e);
        }

        return outputPath.toString();
    }

    private String buildSummaryContent(List<FlightSimulationReport> reports) {
        StringBuilder sb = new StringBuilder();
        sb.append("===============================================================================\n");
        sb.append("                          SIMULATION SUMMARY REPORT\n");
        sb.append("===============================================================================\n\n");
        sb.append("Total reports processed: ").append(reports.size()).append("\n\n");

        for (FlightSimulationReport report : reports) {
            sb.append("-------------------------------------------------------------------------------\n");
            sb.append("  Date Added:       ").append(report.dateAdded()).append("\n");
            sb.append("  Number of Flights:").append(report.numberOfFlights().toString()).append("\n");
            sb.append("  Decision:         ").append(report.decision()).append("\n");
            sb.append("  Violations:       ").append(report.executionStatuses().size()).append("\n");
            sb.append("-------------------------------------------------------------------------------\n\n");
        }

        return sb.toString();
    }
}