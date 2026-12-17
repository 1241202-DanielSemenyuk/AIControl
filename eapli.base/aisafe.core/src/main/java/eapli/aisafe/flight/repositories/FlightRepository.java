package eapli.aisafe.flight.repositories;

import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.domain.FlightPlan;
import eapli.aisafe.flight.dto.FlightPlanSummaryDTO;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.framework.domain.repositories.DomainRepository;
import eapli.framework.domain.repositories.LockableDomainRepository;

import java.util.Optional;

public interface FlightRepository extends DomainRepository<FlightDesignator, Flight>, LockableDomainRepository<FlightDesignator, Flight> {

    /**
     * Checks if an aircraft has no pending flights (all scheduled by the given time or earlier).
     */
    boolean findNoPendingFlightsByAircraft(Aircraft aircraft);

    /**
     * Checks if a FlightPlan with the same ID already exists in DRAFT state.
     */
    boolean findRepeatedFlightPlans(FlightPlan flightPlan);

    /**
     * Finds a Flight by its designator (identity key).
     *
     * @param designator the flight designator
     * @return an Optional containing the Flight if found, empty otherwise
     */
    Optional<Flight> findByDesignator(FlightDesignator designator);

    /**
     * Finds draft flight plans for a given flight designator.
     *
     * @param designator the flight designator
     * @return iterable of draft flight plan summaries
     */
    Iterable<FlightPlanSummaryDTO> findDraftFlightPlansByDesignator(FlightDesignator designator);

    /**
     * Finds flights that have at least one DRAFT flight plan.
     *
     * @return iterable of flights
     */
    Iterable<Flight> findFlightsWithDraftFlightPlans();

    /**
     * Finds a FlightPlan by its ID and associated Flight Designator.
     *
     * @param designator   the flight designator
     * @param flightPlanId the flight plan id
     * @return an Optional containing the FlightPlan if found, empty otherwise
     */
    Optional<FlightPlan> findFlightPlan(FlightDesignator designator, Long flightPlanId);

    /**
     * Returns {@code true} if the given pilot has at least one active or pending flight plan.
     *
     * <p>A flight plan is considered active/pending if it is in {@code DRAFT} state
     * or if it is {@code APPROVED} and its departure time is still in the future.
     * This is the cross-aggregate invariant check required by US077 (AC3): a pilot
     * cannot be deactivated while they have assigned flight plans.</p>
     *
     * <p>Implementations must execute a single SQL {@code EXISTS} subquery at the
     * database level — no {@link Flight} aggregate should be materialised in the
     * application heap.</p>
     *
     * @param pilot the pilot to check; must not be {@code null}
     * @return {@code true} if the pilot has at least one active/pending flight plan,
     *         {@code false} otherwise
     */
    boolean hasActivePlanForPilot(Pilot pilot);
}
