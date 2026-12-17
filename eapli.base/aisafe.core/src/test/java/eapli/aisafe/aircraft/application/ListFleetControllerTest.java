package eapli.aisafe.aircraft.application;

import eapli.aisafe.aircraft.DTO.AircraftDTO;
import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.aircraft.repositories.AircraftRepository;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.manufacturermanagement.repositories.ManufacturerRepository;
import eapli.aisafe.registeraircraftmodel.DTO.AircraftModelDTO;
import eapli.aisafe.registeraircraftmodel.DTO.ManufacturerDTO;
import eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

public class ListFleetControllerTest {

    private AuthorizationService authz;
    private RepositoryFactory repoFactory;
    private ATCCollaboratorRepository collabRepo;
    private AircraftRepository aircraftRepo;
    private AirCraftModelRepository modelRepo;
    private ManufacturerRepository makerRepo;

    private ListFleetController controller;

    private UserSession session;
    private SystemUser systemUser;
    private ATCCollaborator collaborator;
    private AirTransportCompany company;

    @BeforeEach
    public void setUp() {
        authz = mock(AuthorizationService.class);
        repoFactory = mock(RepositoryFactory.class);
        collabRepo = mock(ATCCollaboratorRepository.class);
        aircraftRepo = mock(AircraftRepository.class);
        modelRepo = mock(AirCraftModelRepository.class);
        makerRepo = mock(ManufacturerRepository.class);

        when(repoFactory.atcCollaborators()).thenReturn(collabRepo);
        when(repoFactory.aircrafts()).thenReturn(aircraftRepo);
        when(repoFactory.aircraftModels()).thenReturn(modelRepo);
        when(repoFactory.manufacturers()).thenReturn(makerRepo);

        session = mock(UserSession.class);
        systemUser = mock(SystemUser.class);
        collaborator = mock(ATCCollaborator.class);
        company = mock(AirTransportCompany.class);

        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(systemUser);
        when(systemUser.email()).thenReturn(EmailAddress.valueOf("test@test.com"));
        when(collabRepo.findByEmail("test@test.com")).thenReturn(Optional.of(collaborator));
        when(collaborator.airTransportCompany()).thenReturn(company);

        controller = new ListFleetController(authz, repoFactory);
    }

    @Test
    public void ensureCannotCreateControllerWithoutSession() {
        when(authz.session()).thenReturn(Optional.empty());
        assertThrows(IllegalStateException.class, () -> new ListFleetController(authz, repoFactory));
    }

    /*@Test
    public void ensureCannotCreateControllerIfUserIsNotCollaborator() {
        when(collabRepo.findByEmail("test@test.com")).thenReturn(Optional.empty());
        assertThrows(IllegalStateException.class, () -> new ListFleetController(authz, repoFactory));
    }*/

    @Test
    public void ensureListFleetRequiresAuthorization() {
        doThrow(new IllegalStateException("Unauthorized")).when(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        assertThrows(IllegalStateException.class, () -> controller.listFleet());
    }

    @Test
    public void ensureListFleetByCapacityRejectsNegativeCapacity() {
        assertThrows(IllegalArgumentException.class, () -> controller.listFleetByCapacity(-1));
    }

    @Test
    public void ensureListFleetByAgeRejectsNegativeAge() {
        assertThrows(IllegalArgumentException.class, () -> controller.listFleetByAge(-5));
    }

    @Test
    public void ensureListFleetByMakerRejectsNullOrEmptyMaker() {
        assertThrows(IllegalArgumentException.class, () -> controller.listFleetByMaker((String) null));
        assertThrows(IllegalArgumentException.class, () -> controller.listFleetByMaker(""));
        assertThrows(NullPointerException.class, () -> controller.listFleetByMaker((ManufacturerDTO) null));
    }

    @Test
    public void ensureListFleetByModelRejectsNullOrEmptyModel() {
        assertThrows(IllegalStateException.class, () -> controller.listFleetByModel("Airbus", null));
        assertThrows(IllegalStateException.class, () -> controller.listFleetByModel("Airbus", ""));
        assertThrows(IllegalStateException.class, () -> controller.listFleetByModel(null, "A320"));
        assertThrows(IllegalStateException.class, () -> controller.listFleetByModel("", "A320"));
        assertThrows(IllegalStateException.class, () -> controller.listFleetByModel((AircraftModelDTO) null));
    }
    
    /*@Test
    public void ensureListFleetDelegatesToServiceAndReturnsDTO() {
        when(aircraftRepo.getAircraftsPerCompany(company)).thenReturn(Collections.emptyList());
        
        Iterable<AircraftDTO> result = controller.listFleet();
        
        assertTrue(!result.iterator().hasNext());
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        verify(aircraftRepo).getAircraftsPerCompany(company);
    }*/

    @Test
    public void ensureGetManufacturersDelegatesToRepoAndReturnsDTO() {
        when(makerRepo.findAll()).thenReturn(Collections.emptyList());

        Iterable<ManufacturerDTO> result = controller.getManufacturers();

        assertTrue(!result.iterator().hasNext());
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        verify(makerRepo).findAll();
    }

    @Test
    public void ensureGetAircraftModelsDelegatesToRepoAndReturnsDTO() {
        when(modelRepo.findAll()).thenReturn(Collections.emptyList());

        Iterable<AircraftModelDTO> result = controller.getAircraftModels();

        assertTrue(!result.iterator().hasNext());
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        verify(modelRepo).findAll();
    }
}
