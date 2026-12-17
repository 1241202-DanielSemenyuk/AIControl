package eapli.aisafe.simulationreport.application;

import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.simulationreport.application.SummaryReportController;
import eapli.aisafe.simulationreport.domain.FlightSimulationReport;
import eapli.aisafe.simulationreport.domain.service.SimulationSummaryService;
import eapli.aisafe.simulationreport.parsing.FileHandler;
import eapli.aisafe.simulationreport.parsing.SimulationResultParser;
import eapli.aisafe.simulationreport.repositories.FlightSimulationReportRepository;
import eapli.framework.domain.repositories.TransactionalContext;

import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.*;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SummaryReportControllerTest {

        private RepositoryFactory repoFactory;
        private TransactionalContext txCtx;
        private FlightSimulationReportRepository reportRepo;
        private FileHandler fileHandler;
        private SimulationResultParser parser;
        private SummaryReportController controller;
        private AuthorizationService authz;

        @BeforeEach
        void setUp() {
            authz       = mock(AuthorizationService.class);
            repoFactory = mock(RepositoryFactory.class);
            txCtx       = mock(TransactionalContext.class);
            reportRepo  = mock(FlightSimulationReportRepository.class);
            fileHandler = mock(FileHandler.class);
            parser      = mock(SimulationResultParser.class);

            when(repoFactory.newTransactionalContext()).thenReturn(txCtx);
            when(repoFactory.simulationReports(txCtx)).thenReturn(reportRepo);

            controller = new SummaryReportController(authz, repoFactory, fileHandler);
        }

        // helper — builds a spy service with mocked parser and fileHandler
        private SimulationSummaryService spyService() {
            SimulationSummaryService real = new SimulationSummaryService(reportRepo, fileHandler, parser);
            return spy(real);
        }

        @Test
        @DisplayName("generateSummary() - returns summary file path on success")
        void generateSummary_success_returnsFilePath() {
            when(fileHandler.listPendingFiles()).thenReturn(List.of());
            when(fileHandler.createSummaryFile(anyList())).thenReturn("output/summary.txt");

            SummaryReportController spyController = spy(controller);
            doReturn(spyService()).when(spyController).buildService();

            assertEquals("output/summary.txt", spyController.generateSummary());
        }

        @Test
        @DisplayName("generateSummary() - commits transaction on success")
        void generateSummary_success_commitsTransaction() {
            when(fileHandler.listPendingFiles()).thenReturn(List.of());
            when(fileHandler.createSummaryFile(anyList())).thenReturn("output/summary.txt");

            SummaryReportController spyController = spy(controller);
            doReturn(spyService()).when(spyController).buildService();

            spyController.generateSummary();

            verify(txCtx, times(1)).commit();
        }

        @Test
        @DisplayName("generateSummary() - does not commit if service throws")
        void generateSummary_serviceThrows_doesNotCommit() {
            SimulationSummaryService badService = mock(SimulationSummaryService.class);
            when(badService.processPendingReports()).thenThrow(new RuntimeException("Processing failed"));

            SummaryReportController spyController = spy(controller);
            doReturn(badService).when(spyController).buildService();

            assertThrows(RuntimeException.class, spyController::generateSummary);
            verify(txCtx, never()).commit();
        }

        @Test
        @DisplayName("generateSummary() - empty directory returns summary path without error")
        void generateSummary_emptyDirectory_returnsPathWithoutError() {
            when(fileHandler.listPendingFiles()).thenReturn(List.of());
            when(fileHandler.createSummaryFile(anyList())).thenReturn("output/summary_empty.txt");

            SummaryReportController spyController = spy(controller);
            doReturn(spyService()).when(spyController).buildService();

            assertNotNull(spyController.generateSummary());
            verify(txCtx, times(1)).commit();
        }

        @Test
        @DisplayName("generateSummary() - transaction commit failure propagates exception")
        void generateSummary_commitFailure_throwsException() {
            when(fileHandler.listPendingFiles()).thenReturn(List.of());
            when(fileHandler.createSummaryFile(anyList())).thenReturn("output/summary.txt");
            doThrow(new RuntimeException("Commit failed")).when(txCtx).commit();

            SummaryReportController spyController = spy(controller);
            doReturn(spyService()).when(spyController).buildService();

            assertThrows(RuntimeException.class, spyController::generateSummary);
        }

        @Test
        @DisplayName("generateSummary() - non-duplicate report is saved")
        void generateSummary_nonDuplicateReport_isSaved() {
            FlightSimulationReport mockReport = mock(FlightSimulationReport.class);
            File mockFile = mock(File.class);

            when(fileHandler.listPendingFiles()).thenReturn(List.of(mockFile));
            when(parser.parse(mockFile)).thenReturn(mockReport);
            when(reportRepo.findDuplicate(mockReport)).thenReturn(false);
            when(fileHandler.createSummaryFile(anyList())).thenReturn("output/summary.txt");

            SummaryReportController spyController = spy(controller);
            doReturn(spyService()).when(spyController).buildService();

            spyController.generateSummary();

            verify(reportRepo, times(1)).save(mockReport);
        }

        @Test
        @DisplayName("generateSummary() - duplicate report is not saved")
        void generateSummary_duplicateReport_notSaved() {
            FlightSimulationReport mockReport = mock(FlightSimulationReport.class);
            File mockFile = mock(File.class);

            when(fileHandler.listPendingFiles()).thenReturn(List.of(mockFile));
            when(parser.parse(mockFile)).thenReturn(mockReport);
            when(reportRepo.findDuplicate(mockReport)).thenReturn(true);
            when(fileHandler.createSummaryFile(anyList())).thenReturn("output/summary.txt");

            SummaryReportController spyController = spy(controller);
            doReturn(spyService()).when(spyController).buildService();

            spyController.generateSummary();

            verify(reportRepo, never()).save(any());
        }

}