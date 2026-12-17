package eapli.aisafe.persistence.impl.inmemory;

import eapli.aisafe.simulationreport.domain.FlightSimulationReport;
import eapli.aisafe.simulationreport.repositories.FlightSimulationReportRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.time.LocalDate;

public class InMemoryFlightSimulationReportRepository
        extends InMemoryDomainRepository<FlightSimulationReport, Long>
        implements FlightSimulationReportRepository {

    @Override
    public boolean findDuplicate(final FlightSimulationReport report) {
        return matchOne(e ->
                        e.numberOfFlights().equals(report.numberOfFlights()) &&
                        e.decision().equals(report.decision()) &&

                        e.executionStatuses().size() == report.executionStatuses().size() &&
                        e.executionStatuses().equals(report.executionStatuses()) &&

                        e.trajectory().size() == report.trajectory().size() &&
                        e.trajectory().equals(report.trajectory())
        ).isPresent();
    }

    @Override
    public Iterable<FlightSimulationReport> findByDateAddedBetween(
            final LocalDate startDate, final LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Report date range cannot contain null values.");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Report start date cannot be after end date.");
        }

        return match(report -> {
            final LocalDate dateAdded = report.dateAdded().date();
            return !dateAdded.isBefore(startDate) && !dateAdded.isAfter(endDate);
        });
    }
}
