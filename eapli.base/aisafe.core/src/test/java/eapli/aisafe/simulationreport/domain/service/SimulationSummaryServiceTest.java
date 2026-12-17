package eapli.aisafe.simulationreport.domain.service;

import eapli.aisafe.simulationreport.domain.FlightSimulationReport;
import eapli.aisafe.simulationreport.domain.service.SimulationSummaryService;
import eapli.aisafe.simulationreport.parsing.FileHandler;
import eapli.aisafe.simulationreport.parsing.SimulationResultParser;
import eapli.aisafe.simulationreport.repositories.FlightSimulationReportRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SimulationSummaryServiceTest {

    private FlightSimulationReportRepository reportRepo;
    private FileHandler fileHandler;
    private SimulationResultParser parser;
    private SimulationSummaryService service;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        reportRepo  = mock(FlightSimulationReportRepository.class);
        fileHandler = mock(FileHandler.class);
        parser      = mock(SimulationResultParser.class);
        service     = new SimulationSummaryService(reportRepo, fileHandler, parser);
    }

    @Test
    @DisplayName("processPendingReports() - saves non-duplicate report and returns summary path")
    void processPendingReports_savesReports_returnsSummaryPath() {
        File file = new File("report.txt");
        FlightSimulationReport mockReport = mock(FlightSimulationReport.class);

        when(fileHandler.listPendingFiles()).thenReturn(List.of(file));
        when(parser.parse(file)).thenReturn(mockReport);
        when(reportRepo.findDuplicate(mockReport)).thenReturn(false);
        when(fileHandler.createSummaryFile(anyList())).thenReturn("output/summary.txt");

        String result = service.processPendingReports();

        verify(reportRepo, times(1)).save(mockReport);
        assertEquals("output/summary.txt", result);
    }

    @Test
    @DisplayName("processPendingReports() - skips duplicate reports")
    void processPendingReports_skipsDuplicates() {
        File file = new File("report.txt");
        FlightSimulationReport mockReport = mock(FlightSimulationReport.class);

        when(fileHandler.listPendingFiles()).thenReturn(List.of(file));
        when(parser.parse(file)).thenReturn(mockReport);
        when(reportRepo.findDuplicate(mockReport)).thenReturn(true);
        when(fileHandler.createSummaryFile(anyList())).thenReturn("output/summary.txt");

        service.processPendingReports();

        verify(reportRepo, never()).save(any());
    }

    @Test
    @DisplayName("processPendingReports() - empty file list returns summary with no saves")
    void processPendingReports_emptyFileList_noSaves() {
        when(fileHandler.listPendingFiles()).thenReturn(List.of());
        when(fileHandler.createSummaryFile(anyList())).thenReturn("output/summary.txt");

        String result = service.processPendingReports();

        verify(reportRepo, never()).save(any());
        verify(reportRepo, never()).findDuplicate(any());
        assertEquals("output/summary.txt", result);
    }

    @Test
    @DisplayName("processPendingReports() - multiple files, only non-duplicates saved")
    void processPendingReports_multipleFiles_onlyNonDuplicatesSaved() {
        File file1 = new File("report1.txt");
        File file2 = new File("report2.txt");
        FlightSimulationReport mockReport1 = mock(FlightSimulationReport.class);
        FlightSimulationReport mockReport2 = mock(FlightSimulationReport.class);

        when(fileHandler.listPendingFiles()).thenReturn(List.of(file1, file2));
        when(parser.parse(file1)).thenReturn(mockReport1);
        when(parser.parse(file2)).thenReturn(mockReport2);
        when(reportRepo.findDuplicate(mockReport1)).thenReturn(false);
        when(reportRepo.findDuplicate(mockReport2)).thenReturn(true);
        when(fileHandler.createSummaryFile(anyList())).thenReturn("output/summary.txt");

        service.processPendingReports();

        verify(reportRepo, times(1)).save(mockReport1);
        verify(reportRepo, never()).save(mockReport2);
    }

    @Test
    @DisplayName("processPendingReports() - repo save failure propagates exception")
    void processPendingReports_repoSaveFailure_throwsException() {
        File file = new File("report.txt");
        FlightSimulationReport mockReport = mock(FlightSimulationReport.class);

        when(fileHandler.listPendingFiles()).thenReturn(List.of(file));
        when(parser.parse(file)).thenReturn(mockReport);
        when(reportRepo.findDuplicate(mockReport)).thenReturn(false);
        doThrow(new RuntimeException("DB error")).when(reportRepo).save(mockReport);

        assertThrows(RuntimeException.class, () -> service.processPendingReports());
    }

    @Test
    @DisplayName("processPendingReports() - summary file creation failure propagates exception")
    void processPendingReports_summaryCreationFailure_throwsException() {
        File file = new File("report.txt");
        FlightSimulationReport mockReport = mock(FlightSimulationReport.class);

        when(fileHandler.listPendingFiles()).thenReturn(List.of(file));
        when(parser.parse(file)).thenReturn(mockReport);
        when(reportRepo.findDuplicate(mockReport)).thenReturn(false);
        when(fileHandler.createSummaryFile(anyList())).thenThrow(new RuntimeException("Disk full"));

        assertThrows(RuntimeException.class, () -> service.processPendingReports());
    }
}
