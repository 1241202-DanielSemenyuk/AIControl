package eapli.aisafe.reporting.DTO;

import java.time.YearMonth;

public record MonthlyStatisticsDTO(
        YearMonth period,
        int simulationReports,
        int totalFlights,
        int successfulSimulations,
        int unsuccessfulSimulations,
        int flightsWithSafetyViolations,
        int violationsInSuccessfulSimulations,
        int violationsInUnsuccessfulSimulations) {

    public double successRate() {
        if (simulationReports == 0) {
            return 0.0;
        }
        return successfulSimulations * 100.0 / simulationReports;
    }
}
