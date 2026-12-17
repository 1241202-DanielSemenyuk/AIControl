package eapli.aisafe.flight.domain.service;

import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.domain.FlightPlan;
import eapli.aisafe.flight.domain.FlightPlanContent;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.framework.domain.repositories.TransactionalContext;

import java.time.LocalDateTime;

/**
 * Application Service responsible for orchestrating the creation of a
 * {@link FlightPlan}
 * inside an existing {@link Flight}.
 * <p>
 * This service ensures the creation is executed within a transactional context
 * and delegates the actual instantiation to the aggregate root.
 */
public class CreateFlightPlanService {

    private final FlightRepository flightRepo;
    private final TransactionalContext tx;

    public CreateFlightPlanService(final FlightRepository flightRepo, final TransactionalContext tx) {
        this.flightRepo = flightRepo;
        this.tx = tx;
    }

    /**
     * Creates and attaches a new flight plan to an existing flight.
     *
     * @param flightDesignator the designator of the parent flight
     * @param dslContent       the raw content of the flight plan (e.g., JSON, XML)
     * @param type             the format type of the DSL content
     * @param date             the expected departure date and time
     * @return the created {@link FlightPlan} entity, or null if the commit fails or
     *         is voided
     * @throws IllegalArgumentException if the flight does not exist
     * @throws RuntimeException         if an error occurs during the transaction
     */
    public FlightPlan createFlightPlan(final String flightDesignator, final String dslContent,
            final FlightPlanContent.Type type, final LocalDateTime date) {

        FlightPlan flightPlan = null;

        this.tx.beginTransaction();
        try {

            Flight flight = flightRepo.findByDesignator(new FlightDesignator(flightDesignator))
                    .orElseThrow(() -> new IllegalArgumentException("Flight does not exist"));

            flightPlan = flight.addFlightPlan(date, dslContent, type);
            flightRepo.save(flight);
            tx.commit();

        } catch (Exception e) {
            tx.rollback();
            throw new RuntimeException(e);
        }

        return flightPlan;

    }

}
