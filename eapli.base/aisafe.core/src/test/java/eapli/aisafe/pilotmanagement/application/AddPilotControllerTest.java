package eapli.aisafe.pilotmanagement.application;

import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.pilotmanagement.application.dto.PilotDTO;
import eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.domain.repositories.TransactionalContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AddPilotControllerTest {

    private AuthorizationService authzMock;
    private RepositoryFactory repoFactoryMock;
    private RegisterPilotService registerPilotServiceMock;
    private ATCCollaboratorRepository atcCollabRepoMock;
    private AirCraftModelRepository aircraftModelRepoMock;
    private TransactionalContext txMock;

    private AddPilotController controller;

    private UserSession dummySession;
    private SystemUser dummySessionUser;
    private ATCCollaborator dummyCollaborator;
    private AirTransportCompany dummyCompany;

    private static final String ATCC_EMAIL = "atcc@company.com";
    private static final Long COMPANY_ID = 42L;
    private static final Set<Long> VALID_MODEL_IDS = Set.of(1L, 2L);

    @BeforeEach
    public void setUp() {
        authzMock = mock(AuthorizationService.class);
        repoFactoryMock = mock(RepositoryFactory.class);
        registerPilotServiceMock = mock(RegisterPilotService.class);
        atcCollabRepoMock = mock(ATCCollaboratorRepository.class);
        aircraftModelRepoMock = mock(AirCraftModelRepository.class);
        txMock = mock(TransactionalContext.class);

        when(repoFactoryMock.atcCollaborators()).thenReturn(atcCollabRepoMock);
        when(repoFactoryMock.aircraftModels()).thenReturn(aircraftModelRepoMock);
        when(repoFactoryMock.newTransactionalContext()).thenReturn(txMock);

        dummySession = mock(UserSession.class);
        dummySessionUser = mock(SystemUser.class);
        dummyCollaborator = mock(ATCCollaborator.class);
        dummyCompany = mock(AirTransportCompany.class);

        when(authzMock.session()).thenReturn(Optional.of(dummySession));
        when(dummySession.authenticatedUser()).thenReturn(dummySessionUser);
        when(dummySessionUser.email()).thenReturn(EmailAddress.valueOf(ATCC_EMAIL));
        when(atcCollabRepoMock.findByEmail(ATCC_EMAIL)).thenReturn(Optional.of(dummyCollaborator));
        when(dummyCollaborator.airTransportCompany()).thenReturn(dummyCompany);
        when(dummyCompany.identity()).thenReturn(COMPANY_ID);
        
        controller = new AddPilotController(authzMock, repoFactoryMock, registerPilotServiceMock);
    }

    @Test
    public void ensureAvailableAircraftModelsDelegatesToRepository() {
        controller.availableAircraftModels();

        verify(authzMock).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        verify(aircraftModelRepoMock, times(1)).findAll();
    }

    @Test
    public void ensureAvailableAircraftModelsRejectsUnauthorizedUser() {
        doThrow(new IllegalStateException("Unauthorized"))
                .when(authzMock).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        assertThrows(IllegalStateException.class, () -> controller.availableAircraftModels());
    }

    @Test
    public void ensureAddPilotThrowsWhenATCCollaboratorNotFound() {
        final UserRegistryDTO dto = mock(UserRegistryDTO.class);

        when(atcCollabRepoMock.findByEmail(ATCC_EMAIL)).thenReturn(Optional.empty());

        final IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> controller.addPilot(dto, VALID_MODEL_IDS));

        assertTrue(ex.getMessage().contains("not registered as a valid ATC Collaborator"));
    }

    @Test
    public void ensureAddPilotHappyPathDelegatesToService() {
        // Arrange
        final UserRegistryDTO dto = mock(UserRegistryDTO.class);
        final PilotDTO expectedDTO = mock(PilotDTO.class);
        when(registerPilotServiceMock.registerPilot(dto, VALID_MODEL_IDS, COMPANY_ID)).thenReturn(expectedDTO);

        // Act
        final PilotDTO result = controller.addPilot(dto, VALID_MODEL_IDS);

        // Assert
        assertSame(expectedDTO, result);
        verify(authzMock, times(1)).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        verify(registerPilotServiceMock, times(1)).registerPilot(dto, VALID_MODEL_IDS, COMPANY_ID);
    }

    @Test
    public void ensureAddPilotUsesCompanyFromSessionNotFromInput() {
        // Arrange — AC2: company must come from the authenticated session, not from any user input
        final UserRegistryDTO dto = mock(UserRegistryDTO.class);
        final Long differentCompanyId = 999L;
        final PilotDTO expectedDTO = mock(PilotDTO.class);

        // The service should be called with the session-resolved COMPANY_ID (42L), never with differentCompanyId
        when(registerPilotServiceMock.registerPilot(dto, VALID_MODEL_IDS, COMPANY_ID)).thenReturn(expectedDTO);

        // Act
        controller.addPilot(dto, VALID_MODEL_IDS);

        // Assert — service was called with session-resolved id, not with any external value
        verify(registerPilotServiceMock).registerPilot(dto, VALID_MODEL_IDS, COMPANY_ID);
        verify(registerPilotServiceMock, never()).registerPilot(dto, VALID_MODEL_IDS, differentCompanyId);
    }
}
