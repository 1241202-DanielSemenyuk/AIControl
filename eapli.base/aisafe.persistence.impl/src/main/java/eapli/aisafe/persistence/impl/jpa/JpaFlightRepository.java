package eapli.aisafe.persistence.impl.jpa;

import eapli.aisafe.Application;
import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.domain.FlightPlan;
import eapli.aisafe.flight.dto.FlightPlanSummaryDTO;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import jakarta.persistence.TypedQuery;

import java.time.LocalDateTime;
import java.util.Optional;

public class JpaFlightRepository extends JpaAutoTxRepository<Flight, FlightDesignator, FlightDesignator>
        implements FlightRepository {

    public JpaFlightRepository(final TransactionalContext autoTx) {
        super(autoTx, "designator");
    }

    public JpaFlightRepository(final String name) {
        super(name, Application.settings().getExtendedPersistenceProperties(), "designator");
    }

    @Override
    public boolean findNoPendingFlightsByAircraft(Aircraft aircraft) {
        final TypedQuery<Long> query = createQuery(
                "SELECT COUNT(DISTINCT f) FROM Flight f LEFT JOIN f.flightPlans fp " +
                "WHERE f.aircraft = :aircraft AND ( (fp.state.state = 'DRAFT') OR (f.approvedFlightPlan.departureTime.time > :now) )",
                Long.class);
        query.setParameter("aircraft", aircraft);
        query.setParameter("now", LocalDateTime.now());
        return query.getSingleResult() == 0;
    }

    @Override
    public boolean findRepeatedFlightPlans(FlightPlan flightPlan) {
        final TypedQuery<Long> query = createQuery(
                "SELECT COUNT(f) FROM Flight f JOIN f.flightPlans fp " +
                        "WHERE fp.id = :id AND ( fp.state.state = 'DRAFT' OR fp.state.state = 'APPROVED')",
                Long.class);
        query.setParameter("id", flightPlan.id());
        return query.getSingleResult() > 0;
    }

    @Override
    public Optional<Flight> findByDesignator(FlightDesignator designator) {
        if (designator == null) {
            return Optional.empty();
        }
        return ofIdentity(designator);
    }

    @Override
    public Iterable<FlightPlanSummaryDTO> findDraftFlightPlansByDesignator(FlightDesignator designator) {
        final TypedQuery<FlightPlanSummaryDTO> query = createQuery(
                "SELECT new eapli.aisafe.flight.dto.FlightPlanSummaryDTO(fp.id, fp.state.state, fp.departureTime.time) " +
                "FROM Flight f JOIN f.flightPlans fp " +
                "WHERE f.designator = :designator AND fp.state.state = 'DRAFT'",
                FlightPlanSummaryDTO.class);
        query.setParameter("designator", designator);
        return query.getResultList();
    }

    @Override
    public Iterable<Flight> findFlightsWithDraftFlightPlans() {
        final TypedQuery<Flight> query = createQuery(
                "SELECT DISTINCT f FROM Flight f JOIN f.flightPlans fp " +
                "WHERE fp.state.state = 'DRAFT'",
                Flight.class);
        return query.getResultList();
    }

    @Override
    public Optional<FlightPlan> findFlightPlan(FlightDesignator designator, Long flightPlanId) {
        final TypedQuery<FlightPlan> query = createQuery(
                "SELECT fp FROM Flight f JOIN f.flightPlans fp " +
                "WHERE f.designator = :designator AND fp.id = :flightPlanId",
                FlightPlan.class);
        query.setParameter("designator", designator);
        query.setParameter("flightPlanId", flightPlanId);
        
        try {
            return Optional.of(query.getSingleResult());
        } catch (jakarta.persistence.NoResultException e) {
            return Optional.empty();
        }
    }

    /**
     * Returns {@code true} if the given pilot has at least one active or pending flight plan.
     *
     * <p>Executes a single SQL {@code EXISTS} subquery at the database level.
     * No {@link eapli.aisafe.flight.domain.Flight} aggregate is materialised in the
     * application heap — the check is purely a predicate evaluated by the database
     * engine (ACID-correct, memory-safe).</p>
     *
     * <p>A plan is considered "active/pending" when:</p>
     * <ul>
     *   <li>it is in {@code DRAFT} state (not yet approved or rejected); or</li>
     *   <li>it is {@code APPROVED} and its departure time is still in the future.</li>
     * </ul>
     */
    @Override
    public boolean hasActivePlanForPilot(eapli.aisafe.pilotmanagement.domain.Pilot pilot) {
        final TypedQuery<Long> query = createQuery(
                "SELECT COUNT(f) FROM Flight f " +
                "LEFT JOIN f.flightPlans fp " +
                "WHERE f.pilot = :pilot " +
                "AND ( fp.state.state = 'DRAFT' " +
                "   OR (f.approvedFlightPlan.departureTime.time > :now) )",
                Long.class);
        query.setParameter("pilot", pilot);
        query.setParameter("now", java.time.LocalDateTime.now());
        return query.getSingleResult() > 0;
    }
}

