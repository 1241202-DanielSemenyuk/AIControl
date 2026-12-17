package eapli.aisafe.flight.application;

import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.domain.service.CreateFlightService;
import eapli.aisafe.flight.domain.service.CreateFlightPlanService;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.aisafe.flightRoute.domain.Schedule;
import eapli.aisafe.flight.domain.FlightPlanContent;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;
import java.util.Arrays;

/**
 * Controller for US080 - Create a flight plan.
 * <p>
 * This controller coordinates the interaction between the Presentation layer (UI) and the
 * Application/Domain services. It enforces authorization (restricting access to Pilots)
 * and directs the workflow for both creating a Flight (if missing) and a Flight Plan.
 */
public class CreateFlightPlanController {

    private final AuthorizationService authz;
    private final TransactionalContext transaction;
    private final CreateFlightPlanService createFlightPlanService;
    private final CreateFlightService createFlightService;
    private final FlightRepository flightRepo;

    public CreateFlightPlanController(final AuthorizationService authz, final RepositoryFactory repoFactory) {
        this.authz = authz;
        this.transaction = repoFactory.newTransactionalContext();
         this.flightRepo = repoFactory.flights(transaction);

        this.createFlightPlanService = new CreateFlightPlanService(flightRepo,transaction);
        this.createFlightService = new CreateFlightService(flightRepo,
                repoFactory.flightRoutes(transaction), repoFactory.aircrafts(transaction), repoFactory.pilots(transaction), transaction);
    }

    /**
     * Retrieves an existing Flight by its designator.
     *
     * @param flightDesignator the unique identifier of the flight
     * @return an {@link Optional} containing the Flight if found, or empty otherwise
     */
    public Optional<Flight> getFlight(String flightDesignator) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
        return flightRepo.ofIdentity(new FlightDesignator(flightDesignator.trim()));
    }

    /**
     * Creates a new Flight in the system using the currently authenticated pilot.
     *
     * @param flightDesignator     the unique designator for the flight
     * @param routeCode            the code of the flight route
     * @param aircraftRegistration the registration of the aircraft
     */
    public void createFlight(String flightDesignator, String routeCode, String aircraftRegistration) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);

        String pilotEmail = authz.session().get().authenticatedUser().email().toString();
        createFlightService.createFlight(flightDesignator.trim(), routeCode.trim(), aircraftRegistration.trim(), pilotEmail.trim());
    }

    /**
     * Retrieves all valid schedules for the route associated with the given flight.
     *
     * @param flightDesignator the designator of the flight
     * @return an iterable collection of {@link Schedule} objects
     * @throws IllegalArgumentException if the flight is not found
     */
    public Iterable<Schedule> getRouteSchedules(String flightDesignator) {

        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
        Flight flight = getFlight(flightDesignator.trim()).orElseThrow(() -> new IllegalArgumentException("Flight not found"));

        return flight.route().scheduledRouteDates();
    }

    /**
     * Retrieves the supported formats for a flight plan content.
     *
     * @return an iterable of {@link FlightPlanContent.Type} (e.g., JSON, XML)
     */
    public Iterable<FlightPlanContent.Type> getFlightPlanTypes() {
        return Arrays.asList(FlightPlanContent.Type.values());
    }

    /**
     * Registers a new flight plan under the specified flight.
     *
     * @param flightDesignator the parent flight's designator
     * @param selectedDateTime the planned departure date and time
     * @param dslContent       the raw DSL string defining the flight plan
     * @param type             the format type of the DSL string
     */
    public void createFlightPlan(String flightDesignator, LocalDateTime selectedDateTime, String dslContent, FlightPlanContent.Type type) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);

        createFlightPlanService.createFlightPlan(flightDesignator.trim(),dslContent.trim(), type, selectedDateTime);
    }
}
