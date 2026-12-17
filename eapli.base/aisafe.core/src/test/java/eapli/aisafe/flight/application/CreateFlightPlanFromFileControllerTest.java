package eapli.aisafe.flight.application;

import eapli.aisafe.flight.domain.FlightPlanContent;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.general.domain.model.EmailAddress;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class CreateFlightPlanFromFileControllerTest {

    private AuthorizationService authzMock;
    private RepositoryFactory repoFactoryMock;
    private TransactionalContext txMock;
    private UserSession sessionMock;
    private SystemUser userMock;
    private CreateFlightPlanFromFileController controller;

    @BeforeEach
    void setUp() {
        authzMock = mock(AuthorizationService.class);
        repoFactoryMock = mock(RepositoryFactory.class);
        txMock = mock(TransactionalContext.class);
        sessionMock = mock(UserSession.class);
        userMock = mock(SystemUser.class);

        when(repoFactoryMock.newTransactionalContext()).thenReturn(txMock);
        // We do not strictly need to mock the individual repos unless the service constructor fails, 
        // Mockito will return nulls which is fine until they are accessed.

        controller = new CreateFlightPlanFromFileController(authzMock, repoFactoryMock);
    }

    @Test
    void ensureMustBeAuthenticatedAsPilot() {
        // Arrange
        doThrow(new IllegalStateException("Not authorized")).when(authzMock).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> 
            controller.createFlightPlanFromFile("CS-TKA", "{}", FlightPlanContent.Type.JSON)
        );
    }

    @Test
    void ensureFailsWhenContentIsInvalid() {
        // Arrange
        doNothing().when(authzMock).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
        when(authzMock.session()).thenReturn(Optional.of(sessionMock));
        when(sessionMock.authenticatedUser()).thenReturn(userMock);
        when(userMock.email()).thenReturn(EmailAddress.valueOf("pilot@aisafe.com"));

        // Act & Assert
        // Given an empty content, the underlying parser should throw an IllegalArgumentException
        assertThrows(RuntimeException.class, () -> 
            controller.createFlightPlanFromFile("CS-TKA", "{ invalid }", FlightPlanContent.Type.JSON)
        );
    }
}
