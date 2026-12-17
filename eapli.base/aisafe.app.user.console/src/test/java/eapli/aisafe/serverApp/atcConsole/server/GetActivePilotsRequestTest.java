package eapli.aisafe.serverApp.atcConsole.server;

import eapli.aisafe.app.user.server.atcConsole.server.GetActivePilotsRequest;
import eapli.aisafe.pilotmanagement.application.RemovePilotController;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.Test;
import org.mockito.MockedStatic;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

public class GetActivePilotsRequestTest {

    @Test
    public void ensureExecutionFailsWhenNoSession() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        when(authz.session()).thenReturn(Optional.empty());

        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class)) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authz);

            GetActivePilotsRequest request = new GetActivePilotsRequest("GET_ACTIVE_PILOTS", new String[0]);
            String response = request.execute();

            assertTrue(response.startsWith("SERVER_ERROR:"));
        }
    }

    @Test
    public void ensureExecutionSucceedsWithData() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        when(authz.session()).thenReturn(Optional.of(mock(eapli.framework.infrastructure.authz.application.UserSession.class)));

        final RemovePilotController controller = mock(RemovePilotController.class);
        final Pilot p1 = mock(Pilot.class);
        when(p1.userProfileId()).thenReturn(EmailAddress.valueOf("pilot1@test.com"));
        when(p1.companyId()).thenReturn(1L);
        when(controller.activePilotsOfCompany()).thenReturn(Arrays.asList(p1));

        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class)) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authz);

            GetActivePilotsRequest request = new GetActivePilotsRequest("GET_ACTIVE_PILOTS", new String[0]);
            request.setController(controller);

            String response = request.execute();
            String expected = "ACTIVE_PILOTS_START\npilot1@test.com,1\nACTIVE_PILOTS_END";
            assertEquals(expected, response);
        }
    }
}
