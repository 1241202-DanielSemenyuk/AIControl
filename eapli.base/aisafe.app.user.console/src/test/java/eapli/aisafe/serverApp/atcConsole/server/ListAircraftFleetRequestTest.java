package eapli.aisafe.serverApp.atcConsole.server;

import eapli.aisafe.aircraft.DTO.AircraftDTO;
import eapli.aisafe.aircraft.application.ListFleetController;
import eapli.aisafe.aircraft.domain.AircraftRegistration;
import eapli.aisafe.app.user.server.atcConsole.server.ListAircraftFleetRequest;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ListAircraftFleetRequestTest {

    // ── Bad-request tests ────────────────────────────────────────────────────

    @Test
    public void ensureModelFilterWithoutArgsReturnsBadRequest() {
        final ListFleetController mockController = mock(ListFleetController.class);

        final ListAircraftFleetRequest request =
                new ListAircraftFleetRequest("LIST_FLEET", new String[]{"MODEL"});
        request.setController(mockController);

        final String response = request.execute();

        assertTrue(response.startsWith("BAD_REQUEST:"));
    }

    @Test
    public void ensureMakerFilterWithoutArgsReturnsBadRequest() {
        final ListFleetController mockController = mock(ListFleetController.class);

        final ListAircraftFleetRequest request =
                new ListAircraftFleetRequest("LIST_FLEET", new String[]{"MAKER"});
        request.setController(mockController);

        final String response = request.execute();

        assertTrue(response.startsWith("BAD_REQUEST:"));
    }

    // ── Good-request tests ───────────────────────────────────────────────────

    @Test
    public void ensureListFleetWithoutArgumentsReturnsEmptyEnvelope() {
        // Arrange
        final ListFleetController mockController = mock(ListFleetController.class);
        when(mockController.listFleet()).thenReturn(Collections.emptyList());

        final ListAircraftFleetRequest request =
                new ListAircraftFleetRequest("LIST_FLEET", new String[0]);
        request.setController(mockController);

        // Act
        final String response = request.execute();

        // Assert
        assertEquals("FLEET_LIST_START\nFLEET_LIST_END", response);
    }

    @Test
    public void ensureListFleetAllKeywordReturnsEmptyEnvelope() {
        // Arrange
        final ListFleetController mockController = mock(ListFleetController.class);
        when(mockController.listFleet()).thenReturn(Collections.emptyList());

        final ListAircraftFleetRequest request =
                new ListAircraftFleetRequest("LIST_FLEET", new String[]{"ALL"});
        request.setController(mockController);

        // Act
        final String response = request.execute();

        // Assert
        assertEquals("FLEET_LIST_START\nFLEET_LIST_END", response);
    }

    @Test
    public void ensureListFleetReturnsFormattedAircraftLines() {
        // Arrange
        final ListFleetController mockController = mock(ListFleetController.class);
        final AircraftDTO dto = new AircraftDTO(
                new AircraftRegistration("CS-ATC"), 180, "ACTIVE", "Boeing", "737-800", 10);
        when(mockController.listFleet()).thenReturn(List.of(dto));

        final ListAircraftFleetRequest request =
                new ListAircraftFleetRequest("LIST_FLEET", new String[0]);
        request.setController(mockController);

        // Act
        final String response = request.execute();

        // Assert
        assertTrue(response.startsWith("FLEET_LIST_START\n"));
        assertTrue(response.contains("CS-ATC,180,ACTIVE,Boeing,737-800,10"));
        assertTrue(response.endsWith("FLEET_LIST_END"));
    }
}
