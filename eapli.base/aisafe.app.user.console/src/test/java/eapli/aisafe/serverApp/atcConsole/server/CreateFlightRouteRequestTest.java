package eapli.aisafe.serverApp.atcConsole.server;

import eapli.aisafe.app.user.server.atcConsole.server.CreateFlightRouteRequest;
import eapli.aisafe.flightRoute.DTO.FlightRouteDTO;
import eapli.aisafe.flightRoute.application.CreateFlightRouteController;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CreateFlightRouteRequestTest {

    // ── Bad-request tests ────────────────────────────────────────────────────

    @Test
    public void ensureMissingArgumentsReturnsBadRequest() {
        final String response = new CreateFlightRouteRequest("CREATE_FLIGHT_ROUTE", new String[]{"1", "2", "CARGO"}).execute();

        assertEquals("BAD_REQUEST: CREATE_FLIGHT_ROUTE - Usage: CREATE_FLIGHT_ROUTE,<startAirportId>,<endAirportId>,<loadType>,<routeType>,<activationDate(YYYY-MM-DD)>,<deactivationDate(YYYY-MM-DD)>[,<scheduledDates...>]\n", response);
    }

    @Test
    public void ensureFiveArgumentsReturnsBadRequest() {
        final String response = new CreateFlightRouteRequest("CREATE_FLIGHT_ROUTE",
                new String[]{"1", "2", "CARGO", "DIRECT", "2030-01-01"}).execute();

        assertTrue(response.startsWith("BAD_REQUEST:"));
    }

    // ── Good-request tests ───────────────────────────────────────────────────

    @Test
    public void ensureValidArgumentsCreateRouteSuccessfully() {
        // Arrange
        final CreateFlightRouteController mockController = mock(CreateFlightRouteController.class);
        when(mockController.createFlightRoute(any(FlightRouteDTO.class))).thenReturn(true);

        final CreateFlightRouteRequest request = new CreateFlightRouteRequest("CREATE_FLIGHT_ROUTE",
                new String[]{"1", "2", "CARGO", "DIRECT", "2030-01-01", "2030-12-31"});
        request.setController(mockController);

        // Act
        final String response = request.execute();

        // Assert
        assertEquals("SUCCESS: Flight route created.", response);
    }

    @Test
    public void ensureDuplicateRouteReturnsError() {
        // Arrange — controller says it is a duplicate
        final CreateFlightRouteController mockController = mock(CreateFlightRouteController.class);
        when(mockController.createFlightRoute(any(FlightRouteDTO.class))).thenReturn(false);

        final CreateFlightRouteRequest request = new CreateFlightRouteRequest("CREATE_FLIGHT_ROUTE",
                new String[]{"1", "2", "CARGO", "DIRECT", "2030-01-01", "2030-12-31"});
        request.setController(mockController);

        // Act
        final String response = request.execute();

        // Assert
        assertTrue(response.startsWith("ERROR: Could not create flight route"));
    }

    @Test
    public void ensureValidArgumentsWithScheduledDatesSucceed() {
        // Arrange
        final CreateFlightRouteController mockController = mock(CreateFlightRouteController.class);
        when(mockController.createFlightRoute(any(FlightRouteDTO.class))).thenReturn(true);

        final CreateFlightRouteRequest request = new CreateFlightRouteRequest("CREATE_FLIGHT_ROUTE",
                new String[]{"3", "4", "PASSENGER", "CHARTER", "2031-03-01", "2031-09-30", "2031-04-15", "2031-05-20"});
        request.setController(mockController);

        // Act
        final String response = request.execute();

        // Assert
        assertEquals("SUCCESS: Flight route created.", response);
    }
}
