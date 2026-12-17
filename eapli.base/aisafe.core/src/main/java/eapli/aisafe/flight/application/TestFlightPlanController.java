package eapli.aisafe.flight.application;

import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.domain.service.TestFlightPlanService;
import eapli.aisafe.flight.dto.FlightPlanSummaryDTO;
import eapli.aisafe.flight.dto.FlightSimulationResultDTO;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

public class TestFlightPlanController {

    private final AuthorizationService authz;
    private final FlightRepository flightRepo;
    private final TestFlightPlanService testService;

    public TestFlightPlanController(final AuthorizationService authz, final RepositoryFactory repoFactory) {
        this.authz = authz;
        TransactionalContext tx = repoFactory.newTransactionalContext();
        this.flightRepo = repoFactory.flights(tx);
        this.testService = new TestFlightPlanService(this.flightRepo, tx);
    }

    public Iterable<Flight> getPendingFlights() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
        return flightRepo.findFlightsWithDraftFlightPlans();
    }

    public Iterable<FlightPlanSummaryDTO> getDraftFlightPlans(String designator) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
        return flightRepo.findDraftFlightPlansByDesignator(new FlightDesignator(designator));
    }

    public FlightSimulationResultDTO testFlightPlan(String designator, Long flightPlanId) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
        try {
            return testService.testFlightPlan(designator, flightPlanId);
        } catch (Exception e) {
            throw new RuntimeException("Simulation failed: " + e.getMessage(), e);
        }
    }
}
