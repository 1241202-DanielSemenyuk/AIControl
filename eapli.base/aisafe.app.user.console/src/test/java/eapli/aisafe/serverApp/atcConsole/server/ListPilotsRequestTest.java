package eapli.aisafe.serverApp.atcConsole.server;

import eapli.aisafe.app.user.server.atcConsole.server.ListPilotsRequest;
import eapli.aisafe.pilotmanagement.application.ListPilotsController;
import eapli.aisafe.pilotmanagement.application.dto.PilotDTO;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.Test;
import org.mockito.MockedStatic;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

public class ListPilotsRequestTest {

    @Test
    public void ensureExecutionFailsWhenNoSession() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        when(authz.session()).thenReturn(Optional.empty());

        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class)) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authz);

            ListPilotsRequest request = new ListPilotsRequest("LIST_PILOTS,0,10", new String[]{"0", "10"});
            String response = request.execute();

            assertTrue(response.startsWith("SERVER_ERROR:"));
        }
    }

    @Test
    public void ensureExecutionFailsWithBadRequestWhenArgumentsMissing() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        when(authz.session()).thenReturn(Optional.of(mock(eapli.framework.infrastructure.authz.application.UserSession.class)));

        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class)) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authz);

            ListPilotsRequest request = new ListPilotsRequest("LIST_PILOTS", new String[0]);
            String response = request.execute();

            assertTrue(response.startsWith("BAD_REQUEST:"));
        }
    }

    @Test
    public void ensureExecutionSucceedsWithData() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        when(authz.session()).thenReturn(Optional.of(mock(eapli.framework.infrastructure.authz.application.UserSession.class)));

        final ListPilotsController controller = mock(ListPilotsController.class);
        final PilotDTO p1 = new PilotDTO("pilot1@test.com", 1L, null, new java.util.TreeSet<>(Set.of(1L, 2L)), Collections.emptySet());
        when(controller.allPilots(0, 10)).thenReturn(Arrays.asList(p1));

        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class)) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authz);

            ListPilotsRequest request = new ListPilotsRequest("LIST_PILOTS,0,10", new String[]{"0", "10"});
            request.setController(controller);

            String response = request.execute();
            String expected = "PILOTS_LIST_START\npilot1@test.com,1,[1, 2]\nPILOTS_LIST_END";
            assertEquals(expected, response);
        }
    }
}
