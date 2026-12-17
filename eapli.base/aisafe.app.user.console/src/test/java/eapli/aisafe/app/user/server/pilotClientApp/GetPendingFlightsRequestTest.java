package eapli.aisafe.app.user.server.pilotClientApp;

import eapli.aisafe.flight.application.TestFlightPlanController;
import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

public class GetPendingFlightsRequestTest {

    @Test
    public void testExecuteSuccessWithData() {
        // Arrange
        Flight f1 = mock(Flight.class);
        when(f1.identity()).thenReturn(new FlightDesignator("TP101"));
        
        Flight f2 = mock(Flight.class);
        when(f2.identity()).thenReturn(new FlightDesignator("FR500"));

        AuthorizationService authz = mock(AuthorizationService.class);
        RepositoryFactory repoFactory = mock(RepositoryFactory.class);

        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> ctxMock = mockStatic(PersistenceContext.class);
             MockedConstruction<TestFlightPlanController> mockedCtrl = Mockito.mockConstruction(TestFlightPlanController.class,
                (mock, context) -> {
                    when(mock.getPendingFlights()).thenReturn(Arrays.asList(f1, f2));
                })) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            ctxMock.when(PersistenceContext::repositories).thenReturn(repoFactory);
            
            GetPendingFlightsRequest request = new GetPendingFlightsRequest("GET_PENDING_FLIGHTS", new String[0]);
            
            // Act
            String response = request.execute();
            
            // Assert
            assertEquals("SUCCESS:TP101;FR500;", response);
        }
    }

    @Test
    public void testExecuteSuccessWithEmptyData() {
        // Arrange
        AuthorizationService authz = mock(AuthorizationService.class);
        RepositoryFactory repoFactory = mock(RepositoryFactory.class);

        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> ctxMock = mockStatic(PersistenceContext.class);
             MockedConstruction<TestFlightPlanController> mockedCtrl = Mockito.mockConstruction(TestFlightPlanController.class,
                (mock, context) -> {
                    when(mock.getPendingFlights()).thenReturn(Collections.emptyList());
                })) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            ctxMock.when(PersistenceContext::repositories).thenReturn(repoFactory);
            
            GetPendingFlightsRequest request = new GetPendingFlightsRequest("GET_PENDING_FLIGHTS", new String[0]);
            
            // Act
            String response = request.execute();
            
            // Assert
            assertEquals("SUCCESS:NONE", response);
        }
    }

    @Test
    public void testExecuteCatchesExceptionAndReturnsServerError() {
        // Arrange
        AuthorizationService authz = mock(AuthorizationService.class);
        RepositoryFactory repoFactory = mock(RepositoryFactory.class);

        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> ctxMock = mockStatic(PersistenceContext.class);
             MockedConstruction<TestFlightPlanController> mockedCtrl = Mockito.mockConstruction(TestFlightPlanController.class,
                (mock, context) -> {
                    when(mock.getPendingFlights()).thenThrow(new RuntimeException("Database timeout"));
                })) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            ctxMock.when(PersistenceContext::repositories).thenReturn(repoFactory);
            
            GetPendingFlightsRequest request = new GetPendingFlightsRequest("GET_PENDING_FLIGHTS", new String[0]);
            
            // Act
            String response = request.execute();
            
            // Assert
            assertTrue(response.startsWith("SERVER_ERROR"));
            assertTrue(response.contains("Database timeout"));
        }
    }
}
