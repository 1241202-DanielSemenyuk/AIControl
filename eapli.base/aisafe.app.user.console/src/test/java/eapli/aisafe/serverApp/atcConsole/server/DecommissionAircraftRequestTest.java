package eapli.aisafe.serverApp.atcConsole.server;

import eapli.aisafe.aircraft.DTO.AircraftDTO;
import eapli.aisafe.aircraft.application.DecommissionAircraftController;
import eapli.aisafe.aircraft.domain.AircraftRegistration;
import eapli.aisafe.app.user.server.atcConsole.server.DecommissionAircraftRequest;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DecommissionAircraftRequestTest {

    // ── Bad-request tests ────────────────────────────────────────────────────

    @Test
    public void ensureMissingRegistrationReturnsBadRequest() {
        final String response = new DecommissionAircraftRequest("DECOMMISSION_AIRCRAFT", new String[0]).execute();

        assertEquals("BAD_REQUEST: DECOMMISSION_AIRCRAFT - Usage: DECOMMISSION_AIRCRAFT,<registration>\n", response);
    }

    @Test
    public void ensureNullArgumentsReturnsBadRequest() {
        final String response = new DecommissionAircraftRequest("DECOMMISSION_AIRCRAFT", null).execute();

        assertTrue(response.startsWith("BAD_REQUEST:"));
    }

    // ── Good-request tests ───────────────────────────────────────────────────

    @Test
    public void ensureDecommissionSuccessWhenAircraftFound() {
        // Arrange
        final DecommissionAircraftController mockController = mock(DecommissionAircraftController.class);
        final AircraftDTO dto = new AircraftDTO(new AircraftRegistration("CS-ATC"), 180, "ACTIVE");
        when(mockController.getAircraftsPerCompany()).thenReturn(List.of(dto));
        when(mockController.decommissionAircraft(any(AircraftDTO.class))).thenReturn(true);

        final DecommissionAircraftRequest request =
                new DecommissionAircraftRequest("DECOMMISSION_AIRCRAFT", new String[]{"CS-ATC"});
        request.setController(mockController);

        // Act
        final String response = request.execute();

        // Assert
        assertEquals("SUCCESS: Aircraft CS-ATC decommissioned.", response);
    }

    @Test
    public void ensureDecommissionFailsWhenAircraftNotInFleet() {
        // Arrange — fleet is empty
        final DecommissionAircraftController mockController = mock(DecommissionAircraftController.class);
        when(mockController.getAircraftsPerCompany()).thenReturn(Collections.emptyList());

        final DecommissionAircraftRequest request =
                new DecommissionAircraftRequest("DECOMMISSION_AIRCRAFT", new String[]{"CS-UNKNOWN"});
        request.setController(mockController);

        // Act
        final String response = request.execute();

        // Assert
        assertTrue(response.startsWith("ERROR: Aircraft CS-UNKNOWN not found"));
    }

    @Test
    public void ensureDecommissionReportsFailureWhenServiceReturnsFalse() {
        // Arrange — controller says decommission not possible (pending flights, etc.)
        final DecommissionAircraftController mockController = mock(DecommissionAircraftController.class);
        final AircraftDTO dto = new AircraftDTO(new AircraftRegistration("CS-ATC"), 180, "ACTIVE");
        when(mockController.getAircraftsPerCompany()).thenReturn(List.of(dto));
        when(mockController.decommissionAircraft(any(AircraftDTO.class))).thenReturn(false);

        final DecommissionAircraftRequest request =
                new DecommissionAircraftRequest("DECOMMISSION_AIRCRAFT", new String[]{"CS-ATC"});
        request.setController(mockController);

        // Act
        final String response = request.execute();

        // Assert
        assertTrue(response.startsWith("ERROR: Could not decommission aircraft CS-ATC"));
    }
}
