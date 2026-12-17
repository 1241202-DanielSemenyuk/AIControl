package eapli.aisafe.serverApp.atcConsole.server;

import eapli.aisafe.app.user.server.atcConsole.server.ListAirportsRequest;
import eapli.aisafe.flightRoute.DTO.AirportDTO;
import eapli.aisafe.flightRoute.application.CreateFlightRouteController;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ListAirportsRequestTest {

    // ── Good-request tests ───────────────────────────────────────────────────

    @Test
    public void ensureListAirportsWithNoAirportsReturnsEmptyEnvelope() {
        // Arrange
        final CreateFlightRouteController mockController = mock(CreateFlightRouteController.class);
        when(mockController.allAirports()).thenReturn(Collections.emptyList());

        final ListAirportsRequest request =
                new ListAirportsRequest("LIST_AIRPORTS", new String[0]);
        request.setController(mockController);

        // Act
        final String response = request.execute();

        // Assert
        assertEquals("AIRPORT_LIST_START\nAIRPORT_LIST_END", response);
    }

    @Test
    public void ensureListAirportsReturnsFormattedAirportLines() {
        // Arrange
        final CreateFlightRouteController mockController = mock(CreateFlightRouteController.class);
        final AirportDTO dto = new AirportDTO(1L, "LIS");
        when(mockController.allAirports()).thenReturn(List.of(dto));

        final ListAirportsRequest request =
                new ListAirportsRequest("LIST_AIRPORTS", new String[0]);
        request.setController(mockController);

        // Act
        final String response = request.execute();

        // Assert
        assertTrue(response.startsWith("AIRPORT_LIST_START\n"));
        assertTrue(response.contains("1,LIS"));
        assertTrue(response.endsWith("AIRPORT_LIST_END"));
    }
}
