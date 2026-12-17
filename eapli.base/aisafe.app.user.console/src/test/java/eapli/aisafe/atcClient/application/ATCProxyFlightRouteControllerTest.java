package eapli.aisafe.atcClient.application;

import eapli.aisafe.app.user.atcClientApp.DTO.FlightRouteProxyDTO;
import eapli.aisafe.app.user.atcClientApp.application.ATCProxyFlightRouteController;
import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ATCProxyFlightRouteControllerTest {

    private ATCClient client;
    private ATCProxyFlightRouteController controller;

    @Before
    public void setUp() {
        client = mock(ATCClient.class);
        controller = new ATCProxyFlightRouteController(client);
    }

    @Test
    public void ensureGetAirportsReturnsListOnSuccess() throws IOException {
        // Arrange
        List<String> expectedAirports = Arrays.asList("1 - OPO", "2 - LIS");
        when(client.receiveList("AIRPORT_LIST_START", "AIRPORT_LIST_END")).thenReturn(expectedAirports);

        // Act
        List<String> result = controller.getAirports();

        // Assert
        assertEquals(expectedAirports, result);
        verify(client).send("LIST_AIRPORTS");
    }

    @Test
    public void ensureCreateFlightRouteSendsCorrectCommand() throws IOException {
        // Arrange
        Long startId = 1L;
        Long endId = 2L;
        String load = "PASSENGERS";
        String route = "REGULAR";
        String startD = "2025-01-01";
        String endD = "2025-12-31";
        String sched1 = "2025-06-01";
        String[] schedules = {sched1};
        
        when(client.receive()).thenReturn("SUCCESS: Route created");

        // Act
        FlightRouteProxyDTO dto = new FlightRouteProxyDTO(startId, endId, load, route, startD, endD, schedules);
        String result = controller.createFlightRoute(dto);

        // Assert
        assertEquals("SUCCESS: Route created", result);
        String expected = "CREATE_FLIGHT_ROUTE,1,2,PASSENGERS,REGULAR,2025-01-01,2025-12-31,2025-06-01";
        verify(client).send(expected);
    }

    @Test
    public void ensureCreateFlightRouteReturnsErrorOnIOException() throws IOException {
        // Arrange
        doThrow(new IOException("Broken pipe")).when(client).send(anyString());

        FlightRouteProxyDTO dto = new FlightRouteProxyDTO(1L, 2L, "L", "R", "S", "E", new String[]{"2025-06-01"});
        // Act
        String result = controller.createFlightRoute(dto);

        // Assert
        assertTrue(result.startsWith("ERROR:"));
    }
}
