package eapli.aisafe.reporting.application;

import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.reporting.DTO.MonthlyReportResultDTO;
import eapli.aisafe.reporting.domain.MonthlyReportAssembler;
import eapli.aisafe.reporting.domain.ReportDocument;
import eapli.aisafe.reporting.export.ReportFileWriter;
import eapli.aisafe.simulationreport.domain.FlightSimulationReport;
import eapli.aisafe.simulationreport.domain.NumberOfFlights;
import eapli.aisafe.simulationreport.domain.SimulationDecision;
import eapli.aisafe.simulationreport.repositories.FlightSimulationReportRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class MonthlyReportControllerTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-06-11T10:00:00Z"), ZoneOffset.UTC);

    private AuthorizationService authz;
    private FlightSimulationReportRepository repository;
    private ReportFileWriter writer;
    private MonthlyReportController controller;

    @Before
    public void setUp() {
        authz = mock(AuthorizationService.class);
        repository = mock(FlightSimulationReportRepository.class);
        writer = mock(ReportFileWriter.class);
        controller = new MonthlyReportController(
                authz, repository, new MonthlyReportAssembler(), writer, FIXED_CLOCK);
    }

    @Test
    public void ensureProductionConstructorUsesRepositoryFactory() {
        final RepositoryFactory repositoryFactory = mock(RepositoryFactory.class);
        when(repositoryFactory.simulationReports()).thenReturn(repository);

        final MonthlyReportController subject =
                new MonthlyReportController(authz, repositoryFactory);

        assertNotNull(subject);
        verify(repositoryFactory).simulationReports();
    }

    @Test
    public void ensureCurrentMonthAndYearAreUsedAutomatically() {
        when(repository.findByDateAddedBetween(any(), any())).thenReturn(List.of());
        when(writer.write(any(ReportDocument.class), any())).thenReturn(
                "montlyReports/monthly-statistics-2026-06.txt");

        final MonthlyReportResultDTO result = controller.generateMonthlyReport();

        assertEquals(YearMonth.of(2026, 6), result.period());
        assertEquals("montlyReports/monthly-statistics-2026-06.txt",
                result.filePath());
        verify(authz).ensureAuthenticatedUserHasAnyOf(
                AiSafeRoles.FLIGHT_CONTROL_OPERATOR);
        verify(repository).findByDateAddedBetween(
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 30));
        verify(writer).write(any(ReportDocument.class),
                eq("monthly-statistics-2026-06"));
    }

    @Test
    public void ensureGeneratedDocumentContainsAggregatedStatistics() {
        final FlightSimulationReport report = mock(FlightSimulationReport.class);
        when(report.numberOfFlights()).thenReturn(new NumberOfFlights(2));
        when(report.decision()).thenReturn(SimulationDecision.approved());
        when(report.executionStatuses()).thenReturn(List.of());
        when(repository.findByDateAddedBetween(any(), any())).thenReturn(List.of(report));
        when(writer.write(any(ReportDocument.class), any())).thenReturn("report.txt");
        final ArgumentCaptor<ReportDocument> document =
                ArgumentCaptor.forClass(ReportDocument.class);

        controller.generateMonthlyReport();

        verify(writer).write(document.capture(), any());
        assertTrueLine(document.getValue(), "Flights performed: 2");
        assertTrueLine(document.getValue(), "Successful simulations: 1");
    }

    @Test
    public void ensureUnauthorizedOperatorCannotQueryOrWriteReport() {
        doThrow(new IllegalStateException("Unauthorized"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(
                        AiSafeRoles.FLIGHT_CONTROL_OPERATOR);

        assertThrows(IllegalStateException.class, controller::generateMonthlyReport);
        verify(repository, never()).findByDateAddedBetween(any(), any());
        verify(writer, never()).write(any(), any());
    }

    private void assertTrueLine(final ReportDocument document, final String expected) {
        final boolean present = document.sections().stream()
                .flatMap(section -> section.lines().stream())
                .anyMatch(expected::equals);
        org.junit.Assert.assertTrue(present);
    }
}
