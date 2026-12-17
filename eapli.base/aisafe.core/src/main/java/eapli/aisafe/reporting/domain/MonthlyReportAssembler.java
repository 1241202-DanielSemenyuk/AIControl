package eapli.aisafe.reporting.domain;

import eapli.aisafe.reporting.DTO.MonthlyStatisticsDTO;
import eapli.aisafe.simulationreport.domain.ExecutionStatus;
import eapli.aisafe.simulationreport.domain.FlightSimulationReport;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class MonthlyReportAssembler {

    private static final DateTimeFormatter PERIOD_FORMAT =
            DateTimeFormatter.ofPattern("MMMM uuuu", Locale.ENGLISH);

    public MonthlyStatisticsDTO assemble(final YearMonth period,
                                         final Iterable<FlightSimulationReport> reports) {

        Objects.requireNonNull(period, "Period cannot be null.");
        Objects.requireNonNull(reports, "Reports cannot be null.");

        int simulationReports = 0;
        int totalFlights = 0;
        int successfulSimulations = 0;
        int unsuccessfulSimulations = 0;
        int violationsInSuccessfulSimulations = 0;
        int violationsInUnsuccessfulSimulations = 0;

        for (final FlightSimulationReport report : reports) {
            simulationReports++;
            totalFlights += report.numberOfFlights().toInt();

            final boolean successful = report.decision().isApproved();
            if (successful) {
                successfulSimulations++;
            } else {
                unsuccessfulSimulations++;
            }

            for (final ExecutionStatus status : report.executionStatuses()) {
                if (status.hasSafetyViolation()) {
                    if (successful) {
                        violationsInSuccessfulSimulations++;
                    } else {
                        violationsInUnsuccessfulSimulations++;
                    }
                }
            }
        }

        return new MonthlyStatisticsDTO(
                period,
                simulationReports,
                totalFlights,
                successfulSimulations,
                unsuccessfulSimulations,
                violationsInSuccessfulSimulations + violationsInUnsuccessfulSimulations,
                violationsInSuccessfulSimulations,
                violationsInUnsuccessfulSimulations);
    }

    public ReportDocument toReport(final MonthlyStatisticsDTO statistics) {
        Objects.requireNonNull(statistics, "Statistics cannot be null.");

        final ReportSection overview = new ReportSection("Overview", List.of(
                "Simulation reports: " + statistics.simulationReports(),
                "Flights performed: " + statistics.totalFlights(),
                "Successful simulations: " + statistics.successfulSimulations(),
                "Unsuccessful simulations: " + statistics.unsuccessfulSimulations(),
                String.format(Locale.ROOT, "Simulation success rate: %.2f%%",
                        statistics.successRate())));

        final ReportSection safety = new ReportSection("Safety", List.of(
                "Flights with safety violations: " + statistics.flightsWithSafetyViolations(),
                "In successful simulations: "
                        + statistics.violationsInSuccessfulSimulations(),
                "In unsuccessful simulations: "
                        + statistics.violationsInUnsuccessfulSimulations()));

        return new ReportDocument(
                "Monthly Statistics Report",
                statistics.period().format(PERIOD_FORMAT),
                List.of(overview, safety));
    }
}
