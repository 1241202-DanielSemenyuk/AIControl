package eapli.aisafe.serverApp.atcConsole.server;

import eapli.aisafe.app.user.server.atcConsole.server.DeactivatePilotRequest;
import eapli.aisafe.pilotmanagement.application.RemovePilotController;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.aisafe.pilotmanagement.repositories.PilotRepository;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.Test;
import org.mockito.MockedStatic;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

public class DeactivatePilotRequestTest {

    @Test
    public void ensureExecutionFailsWhenNoSession() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        when(authz.session()).thenReturn(Optional.empty());

        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class)) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authz);

            DeactivatePilotRequest request = new DeactivatePilotRequest("DEACTIVATE_PILOT,pilot@test.com", new String[]{"pilot@test.com"});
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

            DeactivatePilotRequest request = new DeactivatePilotRequest("DEACTIVATE_PILOT", new String[0]);
            String response = request.execute();

            assertTrue(response.startsWith("BAD_REQUEST:"));
        }
    }

    @Test
    public void ensureExecutionSucceedsWithValidData() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        when(authz.session()).thenReturn(Optional.of(mock(eapli.framework.infrastructure.authz.application.UserSession.class)));

        final RemovePilotController controller = mock(RemovePilotController.class);
        final PilotRepository pilotRepo = mock(PilotRepository.class);
        final RepositoryFactory repoFactory = mock(RepositoryFactory.class);
        when(repoFactory.pilots()).thenReturn(pilotRepo);

        final Pilot pilot = mock(Pilot.class);
        when(pilotRepo.findByEmail(EmailAddress.valueOf("pilot1@test.com"))).thenReturn(Optional.of(pilot));

        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> ctxMock = mockStatic(PersistenceContext.class)) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            ctxMock.when(PersistenceContext::repositories).thenReturn(repoFactory);

            DeactivatePilotRequest request = new DeactivatePilotRequest("DEACTIVATE_PILOT,pilot1@test.com", new String[]{"pilot1@test.com"});
            request.setController(controller);

            String response = request.execute();
            assertEquals("SUCCESS: Pilot pilot1@test.com deactivated.", response);
            verify(controller).deactivatePilot(pilot);
        }
    }
}
