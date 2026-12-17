package eapli.aisafe.persistence.impl.jpa;

import eapli.aisafe.Application;
import eapli.aisafe.simulationreport.domain.ExecutionStatus;
import eapli.aisafe.simulationreport.domain.FlightID;
import eapli.aisafe.simulationreport.domain.FlightSimulationReport;
import eapli.aisafe.simulationreport.repositories.FlightSimulationReportRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class JpaFlightSimulatorReportRepository
        extends JpaAutoTxRepository<FlightSimulationReport, Long, Long>
        implements FlightSimulationReportRepository {

    public JpaFlightSimulatorReportRepository(final TransactionalContext autoTx) {
        super(autoTx, "pk");
    }

    public JpaFlightSimulatorReportRepository(final String name) {
        super(name, Application.settings().getExtendedPersistenceProperties(), "pk");
    }

    @Override
    public boolean findDuplicate(final FlightSimulationReport report) {
        // Different flight plans are expected to have different flight identifiers.
        final String query = "e.numberOfFlights = :num AND e.decision = :dec";

        final Map<String, Object> params = new HashMap<>();
        params.put("num",  report.numberOfFlights());
        params.put("dec",  report.decision());

        final Iterable<FlightSimulationReport> candidates = match(query, params);

        final Set<String> incomingIds = extractFlightIds(report);

        for (final FlightSimulationReport candidate : candidates) {
            if (extractFlightIds(candidate).equals(incomingIds)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public Iterable<FlightSimulationReport> findByDateAddedBetween(
            final LocalDate startDate, final LocalDate endDate) {
        validateDateRange(startDate, endDate);

        final TypedQuery<FlightSimulationReport> query = createQuery(
                "SELECT DISTINCT report FROM FlightSimulationReport report "
                        + "LEFT JOIN FETCH report.executionStatuses "
                        + "WHERE report.dateAdded.date BETWEEN :startDate AND :endDate "
                        + "ORDER BY report.dateAdded.date",
                FlightSimulationReport.class);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        return query.getResultList();
    }

    private void validateDateRange(final LocalDate startDate, final LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Report date range cannot contain null values.");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Report start date cannot be after end date.");
        }
    }

    private Set<String> extractFlightIds(final FlightSimulationReport report) {
        final Set<String> ids = new HashSet<>();
        for (final ExecutionStatus status : report.executionStatuses()) {
            for (final FlightID fid : status.involvedFlights()) {
                ids.add(fid.flightID().toString());
            }
        }
        return ids;
    }
}
