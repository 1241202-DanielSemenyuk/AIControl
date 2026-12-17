package eapli.aisafe.pilotmanagement.application;

import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.pilotmanagement.application.dto.PilotDTO;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.aisafe.pilotmanagement.repositories.PilotRepository;
import eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository;
import eapli.aisafe.usermanagement.application.UserRegistrationService;
import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import eapli.aisafe.userprofilemanagement.domain.UserProfile;
import eapli.aisafe.userprofilemanagement.repositories.UserProfileRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class RegisterPilotServiceTest {

    private UserRegistrationService userRegServiceMock;
    private RepositoryFactory repoFactoryMock;
    private TransactionalContext txMock;
    private UserProfileRepository userProfileRepoMock;
    private PilotRepository pilotRepoMock;
    private AirCraftModelRepository aircraftModelRepoMock;

    private RegisterPilotService service;

    private static final String PILOT_EMAIL = "pilot@aisafe.com";
    private static final Long COMPANY_ID = 42L;
    private static final Set<Long> VALID_MODEL_IDS = Set.of(1L, 2L);

    @BeforeEach
    public void setUp() {
        userRegServiceMock = mock(UserRegistrationService.class);
        repoFactoryMock = mock(RepositoryFactory.class);
        txMock = mock(TransactionalContext.class);
        userProfileRepoMock = mock(UserProfileRepository.class);
        pilotRepoMock = mock(PilotRepository.class);
        aircraftModelRepoMock = mock(AirCraftModelRepository.class);

        when(repoFactoryMock.newTransactionalContext()).thenReturn(txMock);
        when(repoFactoryMock.userProfiles(txMock)).thenReturn(userProfileRepoMock);
        when(repoFactoryMock.pilots(txMock)).thenReturn(pilotRepoMock);
        when(repoFactoryMock.aircraftModels(txMock)).thenReturn(aircraftModelRepoMock);

        when(aircraftModelRepoMock.containsOfIdentity(1L)).thenReturn(true);
        when(aircraftModelRepoMock.containsOfIdentity(2L)).thenReturn(true);

        service = new RegisterPilotService(userRegServiceMock, repoFactoryMock);
    }

    @Test
    public void testSuccessfulRegistration() {
        final UserRegistryDTO dto = mock(UserRegistryDTO.class);
        final SystemUser createdUser = mock(SystemUser.class);
        when(createdUser.email()).thenReturn(EmailAddress.valueOf(PILOT_EMAIL));

        final UserProfile createdProfile = mock(UserProfile.class);
        when(createdProfile.identity()).thenReturn(PILOT_EMAIL);

        when(userRegServiceMock.registerUser(dto)).thenReturn(createdUser);
        when(userProfileRepoMock.findByEmail(PILOT_EMAIL)).thenReturn(Optional.of(createdProfile));
        
        when(pilotRepoMock.save(any(Pilot.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final PilotDTO result = service.registerPilot(dto, VALID_MODEL_IDS, COMPANY_ID);

        assertNotNull(result);
        assertEquals(PILOT_EMAIL, result.email());
        assertEquals(COMPANY_ID, result.companyId());
        assertEquals(VALID_MODEL_IDS.size(), result.certifiedAircraftModelIds().size());

        verify(txMock).beginTransaction();
        verify(txMock).commit();
        verify(txMock).close();
        verify(pilotRepoMock).save(any(Pilot.class));
    }

    @Test
    public void testThrowsWhenCompanyIdIsNull() {
        final UserRegistryDTO dto = mock(UserRegistryDTO.class);
        assertThrows(IllegalArgumentException.class, () -> service.registerPilot(dto, VALID_MODEL_IDS, null));
        verify(txMock, never()).beginTransaction();
    }

    @Test
    public void testThrowsWhenSelectedModelsIsEmpty() {
        final UserRegistryDTO dto = mock(UserRegistryDTO.class);
        assertThrows(IllegalArgumentException.class, () -> service.registerPilot(dto, Set.of(), COMPANY_ID));
        verify(txMock, never()).beginTransaction();
    }

    @Test
    public void testThrowsWhenAircraftModelDoesNotExist() {
        when(aircraftModelRepoMock.containsOfIdentity(3L)).thenReturn(false);
        final UserRegistryDTO dto = mock(UserRegistryDTO.class);
        assertThrows(IllegalArgumentException.class, () -> service.registerPilot(dto, Set.of(3L), COMPANY_ID));
        
        verify(txMock).beginTransaction();
        verify(txMock).rollback();
        verify(txMock).close();
    }

    @Test
    public void testRollbackWhenUserProfileNotFoundAfterRegistration() {
        final UserRegistryDTO dto = mock(UserRegistryDTO.class);
        final SystemUser createdUser = mock(SystemUser.class);
        when(createdUser.email()).thenReturn(EmailAddress.valueOf(PILOT_EMAIL));

        when(userRegServiceMock.registerUser(dto)).thenReturn(createdUser);
        when(userProfileRepoMock.findByEmail(PILOT_EMAIL)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> service.registerPilot(dto, VALID_MODEL_IDS, COMPANY_ID));

        verify(txMock).beginTransaction();
        verify(txMock).rollback();
        verify(txMock).close();
        verify(pilotRepoMock, never()).save(any(Pilot.class));
    }

    @Test
    public void testRollbackWhenPilotSaveFails() {
        final UserRegistryDTO dto = mock(UserRegistryDTO.class);
        final SystemUser createdUser = mock(SystemUser.class);
        when(createdUser.email()).thenReturn(EmailAddress.valueOf(PILOT_EMAIL));

        final UserProfile createdProfile = mock(UserProfile.class);
        when(createdProfile.identity()).thenReturn(PILOT_EMAIL);

        when(userRegServiceMock.registerUser(dto)).thenReturn(createdUser);
        when(userProfileRepoMock.findByEmail(PILOT_EMAIL)).thenReturn(Optional.of(createdProfile));
        
        when(pilotRepoMock.save(any(Pilot.class))).thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () -> service.registerPilot(dto, VALID_MODEL_IDS, COMPANY_ID));

        verify(txMock).beginTransaction();
        verify(txMock).rollback();
        verify(txMock).close();
    }
}
