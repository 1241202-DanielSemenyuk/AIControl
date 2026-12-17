package eapli.aisafe.reporting.application;

import eapli.aisafe.reporting.DTO.MonthlyStatisticsDTO;
import eapli.aisafe.reporting.domain.MonthlyReportAssembler;
import eapli.aisafe.reporting.domain.ReportDocument;
import eapli.aisafe.simulationreport.domain.DateAdded;
import eapli.aisafe.simulationreport.domain.ExecutionStatus;
import eapli.aisafe.simulationreport.domain.FlightID;
import eapli.aisafe.simulationreport.domain.FlightSimulationReport;
import eapli.aisafe.simulationreport.domain.NumberOfFlights;
import eapli.aisafe.simulationreport.domain.SimulationDecision;
import org.junit.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class MonthlyReportAssemblerTest {

    private final MonthlyReportAssembler assembler = new MonthlyReportAssembler();

    @Test
    public void ensureMonthlyStatisticsAggregatePassFailFlightsAndViolations() {
        final FlightSimulationReport successful = report(
                3,
                SimulationDecision.approved(),
                status("SAFETY VIOLATION DETECTED", 1L),
                status("NO VIOLATIONS DETECTED", 2L));
        final FlightSimulationReport unsuccessful = report(
                2,
                SimulationDecision.fail(),
                status("SAFETY VIOLATION DETECTED", 3L),
                status("SAFETY VIOLATION DETECTED", 4L));

        final MonthlyStatisticsDTO result = assembler.assemble(
                YearMonth.of(2026, 6), List.of(successful, unsuccessful));

        assertEquals(2, result.simulationReports());
        assertEquals(5, result.totalFlights());
        assertEquals(1, result.successfulSimulations());
        assertEquals(1, result.unsuccessfulSimulations());
        assertEquals(3, result.flightsWithSafetyViolations());
        assertEquals(1, result.violationsInSuccessfulSimulations());
        assertEquals(2, result.violationsInUnsuccessfulSimulations());
        assertEquals(50.0, result.successRate(), 0.001);
    }

    @Test
    public void ensureEmptyMonthProducesZeroStatisticsAndACompleteReport() {
        final MonthlyStatisticsDTO statistics =
                assembler.assemble(YearMonth.of(2026, 6), List.of());

        final ReportDocument report = assembler.toReport(statistics);

        assertEquals(0.0, statistics.successRate(), 0.001);
        assertEquals("Monthly Statistics Report", report.title());
        assertEquals("June 2026", report.period());
        assertEquals(2, report.sections().size());
        assertTrue(report.sections().get(0).lines()
                .contains("Simulation success rate: 0.00%"));
        assertTrue(report.sections().get(1).lines()
                .contains("Flights with safety violations: 0"));
    }

    private FlightSimulationReport report(final int numberOfFlights,
                                          final SimulationDecision decision,
                                          final ExecutionStatus... statuses) {
        return new FlightSimulationReport(
                new DateAdded(LocalDate.now()),
                new NumberOfFlights(numberOfFlights),
                List.of(statuses),
                Map.of(),
                decision);
    }

    private ExecutionStatus status(final String value, final long flightId) {
        return new ExecutionStatus(value, value, List.of(new FlightID(flightId)));
    }
}
