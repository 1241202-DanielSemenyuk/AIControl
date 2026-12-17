package eapli.aisafe.pilotmanagement.application;

import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.aisafe.pilotmanagement.repositories.PilotRepository;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.aisafe.userprofilemanagement.domain.UserProfile;
import eapli.aisafe.userprofilemanagement.repositories.UserProfileRepository;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Optional;

import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link RemovePilotController} (US077).
 *
 * <p>Validates authorization, context resolution, flight plan invariant checking,
 * and the delegation of deactivation to the EAPLI framework UserManagementService.</p>
 */
public class RemovePilotControllerTest {

    private AuthorizationService authz;
    private ATCCollaboratorRepository atcRepo;
    private PilotRepository pilotRepo;
    private FlightRepository flightRepo;
    private UserProfileRepository userProfileRepo;
    private UserManagementService userManagementService;

    private UserSession session;
    private SystemUser sessionSystemUser;
    private ATCCollaborator atcCollab;
    private AirTransportCompany company;

    private RemovePilotController controller;

    private static final String ATCC_EMAIL = "atc@company.com";
    private static final String PILOT_EMAIL = "pilot@company.com";
    private static final Long COMPANY_ID = 100L;

    @BeforeEach
    public void setUp() {
        authz = mock(AuthorizationService.class);
        atcRepo = mock(ATCCollaboratorRepository.class);
        pilotRepo = mock(PilotRepository.class);
        flightRepo = mock(FlightRepository.class);
        userProfileRepo = mock(UserProfileRepository.class);
        userManagementService = mock(UserManagementService.class);

        session = mock(UserSession.class);
        sessionSystemUser = mock(SystemUser.class);
        atcCollab = mock(ATCCollaborator.class);
        company = mock(AirTransportCompany.class);

        controller = new RemovePilotController(
                authz, atcRepo, pilotRepo, flightRepo, userProfileRepo, userManagementService
        );
    }

    // ── Helper: sets up the full session/context resolution chain ──

    private void givenAuthenticatedSessionResolves() {
        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(sessionSystemUser);
        when(sessionSystemUser.email()).thenReturn(EmailAddress.valueOf(ATCC_EMAIL));
        when(atcRepo.findByEmail(ATCC_EMAIL)).thenReturn(Optional.of(atcCollab));
        when(atcCollab.airTransportCompany()).thenReturn(company);
        when(company.identity()).thenReturn(COMPANY_ID);
    }

    // ── activePilotsOfCompany() ──

    @Test
    public void ensureActivePilotsOfCompanyVerifiesAuthorizationAndDelegatesToRepository() {
        // Arrange
        givenAuthenticatedSessionResolves();
        final Iterable<Pilot> expectedPilots = Collections.emptyList();
        when(pilotRepo.findActiveByCompanyId(COMPANY_ID, 0, 50)).thenReturn(expectedPilots);

        // Act
        final Iterable<Pilot> result = controller.activePilotsOfCompany();

        // Assert
        Assertions.assertSame(expectedPilots, result);
        verify(authz, times(1)).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        verify(pilotRepo, times(1)).findActiveByCompanyId(COMPANY_ID, 0, 50);
    }

    @Test
    public void ensureActivePilotsOfCompanyRejectsUnauthorizedUsers() {
        // Arrange
        doThrow(new IllegalStateException("Unauthorized"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        // Act & Assert
        Assertions.assertThrows(IllegalStateException.class, () -> controller.activePilotsOfCompany());

        // Authorization must fire before any repository call
        verify(pilotRepo, never()).findActiveByCompanyId(anyLong(), anyInt(), anyInt());
    }

    @Test
    public void ensureActivePilotsOfCompanyResolvesCompanyIdFromSessionNeverFromUserInput() {
        // Arrange — AC1: company must come from the authenticated session, not from any user input
        givenAuthenticatedSessionResolves();
        final Long differentCompanyId = 999L;

        // Act
        controller.activePilotsOfCompany();

        // Assert — findActiveByCompanyId is called with the session-resolved COMPANY_ID, never with a different value
        verify(pilotRepo, times(1)).findActiveByCompanyId(COMPANY_ID, 0, 50);
        verify(pilotRepo, never()).findActiveByCompanyId(eq(differentCompanyId), anyInt(), anyInt());
    }

    @Test
    public void ensureActivePilotsOfCompanyThrowsWhenATCCollaboratorNotFound() {
        // Arrange
        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(sessionSystemUser);
        when(sessionSystemUser.email()).thenReturn(EmailAddress.valueOf(ATCC_EMAIL));
        when(atcRepo.findByEmail(ATCC_EMAIL)).thenReturn(Optional.empty());

        // Act & Assert — context resolution fails fast
        Assertions.assertThrows(IllegalStateException.class, () -> controller.activePilotsOfCompany());

        verify(pilotRepo, never()).findActiveByCompanyId(anyLong(), anyInt(), anyInt());
    }

    // ── deactivatePilot() ──

    @Test
    public void ensureDeactivatePilotRejectsUnauthorizedUsers() {
        // Arrange
        doThrow(new IllegalStateException("Unauthorized"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final Pilot pilot = mock(Pilot.class);

        // Act & Assert — authorization must fire before any domain operation
        Assertions.assertThrows(IllegalStateException.class, () -> controller.deactivatePilot(pilot));

        verify(flightRepo, never()).hasActivePlanForPilot(any(Pilot.class));
        verify(userManagementService, never()).deactivateUser(any(SystemUser.class));
    }

    @Test
    public void ensureDeactivatePilotThrowsWhenPilotBelongsToDifferentCompany() {
        // Arrange — AC2: pilot must belong to the session-resolved company
        givenAuthenticatedSessionResolves();

        final Pilot pilot = mock(Pilot.class);
        when(pilot.companyId()).thenReturn(999L); // different company

        // Act & Assert
        final IllegalStateException exception = Assertions.assertThrows(IllegalStateException.class,
                () -> controller.deactivatePilot(pilot));

        Assertions.assertTrue(exception.getMessage().contains("Pilot does not belong to your company"));

        // Invariant check and deactivation must not be reached
        verify(flightRepo, never()).hasActivePlanForPilot(any(Pilot.class));
        verify(userManagementService, never()).deactivateUser(any(SystemUser.class));
    }

    @Test
    public void ensureDeactivatePilotThrowsWhenPilotHasPendingFlights() {
        // Arrange — AC3: flight plan invariant must be checked before any deactivation
        givenAuthenticatedSessionResolves();

        final Pilot pilot = mock(Pilot.class);
        when(pilot.companyId()).thenReturn(COMPANY_ID);
        when(flightRepo.hasActivePlanForPilot(pilot)).thenReturn(true);

        // Act & Assert
        final IllegalStateException exception = Assertions.assertThrows(IllegalStateException.class,
                () -> controller.deactivatePilot(pilot));

        Assertions.assertTrue(exception.getMessage().contains("Cannot deactivate pilot with assigned flight plans"));
        verify(userManagementService, never()).deactivateUser(any(SystemUser.class));
    }

    @Test
    public void ensureDeactivatePilotDelegatesToUserManagementServiceWhenValid() {
        // Arrange — AC4: happy path; UserManagementService is called exactly once
        givenAuthenticatedSessionResolves();

        final Pilot pilot = mock(Pilot.class);
        when(pilot.companyId()).thenReturn(COMPANY_ID);
        when(pilot.userProfileId()).thenReturn(EmailAddress.valueOf(PILOT_EMAIL));
        when(flightRepo.hasActivePlanForPilot(pilot)).thenReturn(false);

        final UserProfile userProfile = mock(UserProfile.class);
        final SystemUser targetSystemUser = mock(SystemUser.class);
        when(userProfile.systemUser()).thenReturn(targetSystemUser);
        when(userProfileRepo.findByEmail(PILOT_EMAIL)).thenReturn(Optional.of(userProfile));

        // Act
        controller.deactivatePilot(pilot);

        // Assert
        verify(flightRepo, times(1)).hasActivePlanForPilot(pilot);
        verify(userProfileRepo, times(1)).findByEmail(PILOT_EMAIL);
        verify(userManagementService, times(1)).deactivateUser(targetSystemUser);
    }

    @Test
    public void ensureDeactivatePilotNeverMutatesPilotAggregate() {
        // Arrange — the Pilot entity must not be modified; deactivation goes through UserManagementService only
        givenAuthenticatedSessionResolves();

        final Pilot pilot = mock(Pilot.class);
        when(pilot.companyId()).thenReturn(COMPANY_ID);
        when(pilot.userProfileId()).thenReturn(EmailAddress.valueOf(PILOT_EMAIL));
        when(flightRepo.hasActivePlanForPilot(pilot)).thenReturn(false);

        final UserProfile userProfile = mock(UserProfile.class);
        final SystemUser targetSystemUser = mock(SystemUser.class);
        when(userProfile.systemUser()).thenReturn(targetSystemUser);
        when(userProfileRepo.findByEmail(PILOT_EMAIL)).thenReturn(Optional.of(userProfile));

        // Act
        controller.deactivatePilot(pilot);

        // Assert — PilotRepository.save must never be called
        verify(pilotRepo, never()).save(any(Pilot.class));
        verify(userManagementService, times(1)).deactivateUser(targetSystemUser);
    }
}