package eapli.aisafe.pilotmanagement.application;

import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.aisafe.pilotmanagement.application.dto.PilotDTO;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Optional;

import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ListPilotsController}.
 *
 * <p>Verifies authorization enforcement, automatic company context resolution from
 * the authenticated session, and correct delegation to {@link ListPilotsService}
 * with the pagination parameters supplied by the caller.</p>
 */
public class ListPilotsControllerTest {

    private AuthorizationService authz;
    private ATCCollaboratorRepository atcRepo;
    private ListPilotsService service;

    private UserSession session;
    private SystemUser systemUser;
    private ATCCollaborator atcCollab;

    private ListPilotsController controller;

    private static final String EMAIL = "test@company.com";
    private static final Long COMPANY_ID = 100L;
    private static final int PAGE = 0;
    private static final int PAGE_SIZE = 10;

    @BeforeEach
    public void setUp() {
        authz = mock(AuthorizationService.class);
        atcRepo = mock(ATCCollaboratorRepository.class);
        service = mock(ListPilotsService.class);

        session = mock(UserSession.class);
        systemUser = mock(SystemUser.class);
        atcCollab = mock(ATCCollaborator.class);

        controller = new ListPilotsController(authz, atcRepo, service);
    }

    @Test
    public void ensureUnauthorizedAccessThrowsException() {
        // Arrange
        doThrow(new IllegalStateException("Unauthorized")).when(authz)
                .ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        // Act & Assert
        Assertions.assertThrows(IllegalStateException.class, () ->
                controller.allPilots(PAGE, PAGE_SIZE));

        verify(service, never()).activePilotsOfCompany(anyLong(), anyInt(), anyInt());
    }

    @Test
    public void ensureMissingSessionThrowsException() {
        // Arrange
        when(authz.session()).thenReturn(Optional.empty());

        // Act & Assert
        Assertions.assertThrows(Exception.class, () ->
                controller.allPilots(PAGE, PAGE_SIZE));

        verify(service, never()).activePilotsOfCompany(anyLong(), anyInt(), anyInt());
    }

    @Test
    public void ensureMissingATCCollaboratorThrowsException() {
        // Arrange
        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(systemUser);
        when(systemUser.email()).thenReturn(EmailAddress.valueOf(EMAIL));
        when(atcRepo.findByEmail(EMAIL)).thenReturn(Optional.empty());

        // Act & Assert
        Assertions.assertThrows(IllegalStateException.class, () ->
                controller.allPilots(PAGE, PAGE_SIZE));

        verify(service, never()).activePilotsOfCompany(anyLong(), anyInt(), anyInt());
    }

    @Test
    public void ensureSuccessfulListingPassesCompanyIdAndPaginationParams() {
        // Arrange
        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(systemUser);
        when(systemUser.email()).thenReturn(EmailAddress.valueOf(EMAIL));
        when(atcRepo.findByEmail(EMAIL)).thenReturn(Optional.of(atcCollab));

        eapli.aisafe.airtransportcompany.domain.AirTransportCompany company =
                mock(eapli.aisafe.airtransportcompany.domain.AirTransportCompany.class);
        when(atcCollab.airTransportCompany()).thenReturn(company);
        when(company.identity()).thenReturn(COMPANY_ID);

        Iterable<PilotDTO> expectedDtos = Collections.emptyList();
        when(service.activePilotsOfCompany(COMPANY_ID, PAGE, PAGE_SIZE)).thenReturn(expectedDtos);

        // Act
        Iterable<PilotDTO> result = controller.allPilots(PAGE, PAGE_SIZE);

        // Assert — result, authorization, and exact delegation (company + page params)
        Assertions.assertSame(expectedDtos, result);
        verify(authz, times(1)).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        verify(service, times(1)).activePilotsOfCompany(COMPANY_ID, PAGE, PAGE_SIZE);
    }

    @Test
    public void ensureDifferentPagesYieldDifferentDelegations() {
        // Arrange — verifies that pagination state flows correctly for page 1
        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(systemUser);
        when(systemUser.email()).thenReturn(EmailAddress.valueOf(EMAIL));
        when(atcRepo.findByEmail(EMAIL)).thenReturn(Optional.of(atcCollab));

        eapli.aisafe.airtransportcompany.domain.AirTransportCompany company =
                mock(eapli.aisafe.airtransportcompany.domain.AirTransportCompany.class);
        when(atcCollab.airTransportCompany()).thenReturn(company);
        when(company.identity()).thenReturn(COMPANY_ID);

        Iterable<PilotDTO> page1Dtos = Collections.emptyList();
        when(service.activePilotsOfCompany(COMPANY_ID, 1, PAGE_SIZE)).thenReturn(page1Dtos);

        // Act
        Iterable<PilotDTO> result = controller.allPilots(1, PAGE_SIZE);

        // Assert
        Assertions.assertSame(page1Dtos, result);
        verify(service, times(1)).activePilotsOfCompany(COMPANY_ID, 1, PAGE_SIZE);
        verify(service, never()).activePilotsOfCompany(COMPANY_ID, 0, PAGE_SIZE);
    }
}
