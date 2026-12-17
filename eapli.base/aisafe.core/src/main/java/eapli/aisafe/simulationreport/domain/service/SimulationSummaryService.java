package eapli.aisafe.simulationreport.domain.service;

import eapli.aisafe.simulationreport.domain.FlightSimulationReport;
import eapli.aisafe.simulationreport.parsing.SimulationResultParser;
import eapli.aisafe.simulationreport.repositories.FlightSimulationReportRepository;
import eapli.aisafe.simulationreport.parsing.FileHandler;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class SimulationSummaryService {

    private final FlightSimulationReportRepository reportRepo;
    private final FileHandler fileHandler;
    private final SimulationResultParser parser;

    public SimulationSummaryService(FlightSimulationReportRepository reportRepo, FileHandler fileHandler) {
        this.reportRepo  = reportRepo;
        this.fileHandler = fileHandler;
        this.parser      = new SimulationResultParser();
    }


    // to tests
    public SimulationSummaryService(FlightSimulationReportRepository reportRepo,
                                    FileHandler fileHandler,
                                    SimulationResultParser parser) {
        this.reportRepo  = reportRepo;
        this.fileHandler = fileHandler;
        this.parser      = parser;
    }

    /**
     * Scans the pending files directory, parses each report, persists non-duplicate
     * entries, and generates a summary file.
     *
     * @return the file path of the generated summary file
     */
    public String processPendingReports() {
        List<File> fileList = fileHandler.listPendingFiles();
        List<FlightSimulationReport> savedReports = new ArrayList<>();

        for (File file : fileList) {
            FlightSimulationReport report = parser.parse(file);

            boolean isDuplicate = reportRepo.findDuplicate(report);
            if (!isDuplicate) {
                reportRepo.save(report);
                savedReports.add(report);
            }
        }

        return fileHandler.createSummaryFile(savedReports);
    }
}