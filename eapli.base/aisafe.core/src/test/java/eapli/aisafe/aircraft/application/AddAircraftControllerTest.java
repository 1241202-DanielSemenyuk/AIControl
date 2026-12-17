package eapli.aisafe.aircraft.application;

import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.aircraft.repositories.AircraftRepository;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.countrymanagement.repositories.CountryRepository;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.general.domain.model.EmailAddress;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AddAircraftControllerTest {

    // Mocked Dependencies
    private AuthorizationService authzMock;
    private AircraftRepository aircraftRepoMock;
    private ATCCollaboratorRepository collabRepoMock;
    private AirCraftModelRepository modelRepoMock;
    private CountryRepository countryRepoMock;

    // Subject under test
    private AddAircraftController controller;

    // Dummies for Context Resolution
    private UserSession dummySession;
    private SystemUser dummyUser;
    private ATCCollaborator dummyCollaborator;
    private AirTransportCompany dummyCompany;
    private AircraftModel dummyModel;

    @BeforeEach
    public void setUp() {
        // 1. Initialize Mocks
        authzMock = mock(AuthorizationService.class);
        aircraftRepoMock = mock(AircraftRepository.class);
        collabRepoMock = mock(ATCCollaboratorRepository.class);
        modelRepoMock = mock(AirCraftModelRepository.class);
        countryRepoMock = mock(CountryRepository.class);

        // 2. Instantiate Controller with Injected Mocks
        controller = new AddAircraftController(authzMock, aircraftRepoMock, collabRepoMock, modelRepoMock, countryRepoMock);

        // 3. Setup common Context Resolution Dummies (AC1)
        dummySession = mock(UserSession.class);
        dummyUser = mock(SystemUser.class);
        dummyCollaborator = mock(ATCCollaborator.class);
        dummyCompany = mock(AirTransportCompany.class);
        dummyModel = mock(AircraftModel.class);

        // Mocking the chain: Session -> User -> Email -> Collaborator -> Company
        when(authzMock.session()).thenReturn(Optional.of(dummySession));
        when(dummySession.authenticatedUser()).thenReturn(dummyUser);
        when(dummyUser.email()).thenReturn(EmailAddress.valueOf("collab@aisafe.com"));
        when(collabRepoMock.findByEmail("collab@aisafe.com")).thenReturn(Optional.of(dummyCollaborator));

        when(dummyCollaborator.airTransportCompany()).thenReturn(dummyCompany);
    }

    @Test
    public void ensureMustBeAuthorizedToAddAircraft() {
        // Arrange
        // Simulate the security framework throwing an exception if the user lacks the required role
        doThrow(new IllegalStateException("Unauthorized user."))
                .when(authzMock).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        // Act & Assert
        assertThrows(IllegalStateException.class, () ->
                        controller.addAircraft("CS-TPA", 10, 20, 100, LocalDate.now().minusYears(1),
                                mock(AircraftModel.class), mock(EngineModel.class), mock(Country.class)),
                "The controller must enforce authorization and reject unauthorized operators."
        );
    }

    @Test
    public void ensureContextResolutionFindsCorrectCompany() {
        // Arrange
        String expectedEmail = "collab@aisafe.com";

        // Create the engine mock to explicitly bypass the Aggregate's Invariant checks
        EngineModel dummyEngine = mock(EngineModel.class);

        // Mock the model to state that the selected engine IS compatible and capacity is enough
        when(dummyModel.compatibleEngines()).thenReturn(List.of(dummyEngine));
        when(dummyModel.maxPassengerCapacity()).thenReturn(200);

        // Act
        // This method should exist in your controller to extract the company automatically (AC1)
        controller.addAircraft("CS-TPA", 10, 20, 100, LocalDate.now().minusYears(1),
                dummyModel, dummyEngine, mock(Country.class));

        // Assert
        // We verify that the controller extracted the email and queried the repository correctly
        verify(collabRepoMock, times(1)).findByEmail(expectedEmail);
    }

    @Test
    public void ensureControllerDelegatesToModelAndCountryRepositories() {
        // Act
        controller.getAvailableModels();
        controller.getAvailableCountries();

        // Assert
        // The controller should not hold data in memory, it must strictly delegate to the persistence layer
        verify(modelRepoMock, times(1)).findAll();
        verify(countryRepoMock, times(1)).findAll();
    }

    @Test
    public void ensureControllerDelegatesToModelForCompatibleEngines() {
        // Arrange
        AircraftModel specificModel = mock(AircraftModel.class);

        // Act
        controller.getCompatibleEnginesForModel(specificModel);

        // Assert
        // We ensure the Information Expert pattern is respected. The controller asks the Model, not the DB.
        verify(specificModel, times(1)).compatibleEngines();
    }

    @Test
    public void ensureControllerSavesNewAircraft() {
        // Arrange
        String registration = "CS-TPA";
        int firstClass = 10, business = 20, economy = 100;
        LocalDate mfgDate = LocalDate.now().minusYears(1);
        EngineModel selectedEngine = mock(EngineModel.class);
        Country selectedCountry = mock(Country.class);

        // To allow the Factory to build without throwing Invariant errors,
        // we must mock the model to say the selected engine IS compatible and capacity is enough
        when(dummyModel.compatibleEngines()).thenReturn(List.of(selectedEngine));
        when(dummyModel.maxPassengerCapacity()).thenReturn(200);

        // Act
        controller.addAircraft(registration, firstClass, business, economy, mfgDate,
                dummyModel, selectedEngine, selectedCountry);

        // Assert
        // The save method on the AircraftRepository should be invoked exactly once with a valid Aircraft object
        verify(aircraftRepoMock, times(1)).save(any(Aircraft.class));
    }
}