package eapli.aisafe.flight.application;

import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TestFlightPlanControllerTest {

    @Mock
    private AuthorizationService authz;

    @Mock
    private RepositoryFactory repoFactory;

    @Mock
    private TransactionalContext txCtx;

    @Mock
    private FlightRepository flightRepo;

    private TestFlightPlanController controller;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(repoFactory.newTransactionalContext()).thenReturn(txCtx);
        when(repoFactory.flights(txCtx)).thenReturn(flightRepo);
        controller = new TestFlightPlanController(authz, repoFactory);
    }

    @Test
    public void ensureGetPendingFlightsRequiresPilot() {
        when(flightRepo.findFlightsWithDraftFlightPlans()).thenReturn(Collections.emptyList());
        controller.getPendingFlights();
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
        verify(flightRepo).findFlightsWithDraftFlightPlans();
    }

    @Test
    public void ensureGetDraftFlightPlansRequiresPilot() {
        String designator = "TP123";
        when(flightRepo.findDraftFlightPlansByDesignator(new FlightDesignator(designator))).thenReturn(Collections.emptyList());
        controller.getDraftFlightPlans(designator);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
        verify(flightRepo).findDraftFlightPlansByDesignator(new FlightDesignator(designator));
    }

    @Test
    public void ensureTestFlightPlanRequiresPilot() {
        assertThrows(RuntimeException.class, () -> controller.testFlightPlan("TP123", 1L));
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
    }

    @Test
    public void ensureTestFlightPlanWrapsException() {
        // Assume auth passes
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
        // It should throw RuntimeException because flightRepo will return empty Optional for the internal service call
        RuntimeException ex = assertThrows(RuntimeException.class, () -> controller.testFlightPlan("TP123", 1L));
        assertTrue(ex.getMessage().contains("Simulation failed"));
    }
}
