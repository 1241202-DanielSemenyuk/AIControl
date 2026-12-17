package eapli.aisafe.serverApp.atcConsole.server;

import eapli.aisafe.app.user.server.atcConsole.server.AddPilotRequest;
import eapli.aisafe.pilotmanagement.application.AddPilotController;
import eapli.aisafe.pilotmanagement.application.dto.PilotDTO;
import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AddPilotRequestTest {

    // ── Bad-request tests ────────────────────────────────────────────────────

    @Test
    public void ensureMissingArgumentsReturnsBadRequest() {
        final String response = new AddPilotRequest("ADD_PILOT", new String[]{"pilot", "pass", "John"}).execute();

        assertEquals("BAD_REQUEST: ADD_PILOT - Usage: ADD_PILOT,<username>,<password>,<firstName>,<lastName>,<email>,<phone>, <clearanceDate(YYYY-MM-DD)>,<modelIds...>, <skill assessments...>,\n", response);
    }

    @Test
    public void ensureSevenArgumentsReturnsBadRequest() {
        // Still one argument short (need at least 8 to include ≥1 modelId)
        final String response = new AddPilotRequest("ADD_PILOT",
                new String[]{"user", "pass", "John", "Doe", "john@aisafe.com", "+351900000000", "2030-01-01"}).execute();

        assertTrue(response.startsWith("BAD_REQUEST:"));
    }

    // ── Good-request tests ───────────────────────────────────────────────────

    @Test
    @SuppressWarnings("unchecked")
    public void ensureValidArgumentsSucceed() {
        // Arrange
        final AddPilotController mockController = mock(AddPilotController.class);
        final PilotDTO stubPilot = new PilotDTO("john@aisafe.com", 1L, null, Set.of(42L), java.util.Collections.emptySet());
        when(mockController.addPilot(any(UserRegistryDTO.class), any(Set.class))).thenReturn(stubPilot);

        final AddPilotRequest request = new AddPilotRequest("ADD_PILOT",
                new String[]{
                        "johnpilot",
                        "Secret1!",
                        "John",
                        "Doe",
                        "john@aisafe.com",
                        "+351900000000",
                        "2030-06-15",
                        "MODELS",
                        "42",
                        "SKILLS",
                        "Skill1",
                        "2020-01-01"
                });
        request.setController(mockController);

        // Act
        final String response = request.execute();

        // Assert
        assertEquals("SUCCESS: Pilot johnpilot added.", response);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void ensureValidArgumentsWithMultipleModelsSucceed() {
        // Arrange
        final AddPilotController mockController = mock(AddPilotController.class);
        final PilotDTO stubPilot = new PilotDTO("janepilot@aisafe.com", 1L, null, Set.of(1L, 2L), java.util.Collections.emptySet());
        when(mockController.addPilot(any(UserRegistryDTO.class), any(Set.class))).thenReturn(stubPilot);

        final AddPilotRequest request = new AddPilotRequest("ADD_PILOT",
                new String[]{
                        "janepilot",
                        "Secret2!",
                        "Jane",
                        "Smith",
                        "janepilot@aisafe.com",
                        "+351911111111",
                        "2031-01-01",
                        "MODELS",
                        "1",
                        "2",
                        "SKILLS",
                        "Skill1",
                        "2020-01-01",
                        "Skill2",
                        "2021-05-10"
                });
        request.setController(mockController);

        // Act
        final String response = request.execute();

        // Assert
        assertEquals("SUCCESS: Pilot janepilot added.", response);
    }

    @Test
    public void ensureInvalidDateReturnsServerError() {
        // Arrange — no mock needed; parsing fails before reaching the controller
        final AddPilotRequest request = new AddPilotRequest("ADD_PILOT",
                new String[]{
                        "user",
                        "pass",
                        "John",
                        "Doe",
                        "john@aisafe.com",
                        "+351900000000",
                        "not-a-date",
                        "MODELS",
                        "1",
                        "SKILLS",
                        "Skill1",
                        "2020-01-01"
                });

        // Act
        final String response = request.execute();

        // Assert — LocalDate.parse throws, caught as SERVER_ERROR
        assertTrue(response.startsWith("SERVER_ERROR:"));
    }

    @Test
    public void ensureMissingMarkersReturnsServerError() {
        AddPilotRequest request = new AddPilotRequest(
                "ADD_PILOT",
                new String[]{
                        "johnpilot",
                        "Secret1!",
                        "John",
                        "Doe",
                        "john@aisafe.com",
                        "+351900000000",
                        "2030-06-15",
                        "42"
                });

        String response = request.execute();

        assertTrue(response.startsWith("SERVER_ERROR:"));
    }
}
