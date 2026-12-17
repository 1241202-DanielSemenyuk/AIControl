package eapli.aisafe.enginemodelmanagement.application;

import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.enginemodelmanagement.domain.AvailableFuels;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.enginemodelmanagement.domain.EngineMotorizationType;
import eapli.aisafe.enginemodelmanagement.domain.FuelSpecification;
import eapli.aisafe.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.aisafe.manufacturermanagement.repositories.ManufacturerRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.util.List;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

public class CreateEngineModelControllerTest {

    private AuthorizationService authz;
    private RepositoryFactory repoFactory;
    private EngineModelService service;
    private CreateEngineModelController controller;

    private MockedStatic<AuthzRegistry> mockedAuthzRegistry;
    private MockedStatic<PersistenceContext> mockedPersistenceContext;
    private MockedConstruction<EngineModelService> mockedService;

    @Before
    public void setUp() {
        // Arrange
        authz = mock(AuthorizationService.class);
        repoFactory = mock(RepositoryFactory.class);

        mockedAuthzRegistry = mockStatic(AuthzRegistry.class);
        mockedPersistenceContext = mockStatic(PersistenceContext.class);

        mockedAuthzRegistry.when(AuthzRegistry::authorizationService).thenReturn(authz);
        mockedPersistenceContext.when(PersistenceContext::repositories).thenReturn(repoFactory);

        final TransactionalContext tx = mock(TransactionalContext.class);
        when(repoFactory.newTransactionalContext()).thenReturn(tx);
        when(repoFactory.engineModels(tx)).thenReturn(mock(EngineModelRepository.class));
        when(repoFactory.manufacturers(tx)).thenReturn(mock(ManufacturerRepository.class));

        mockedService = mockConstruction(EngineModelService.class);

        controller = new CreateEngineModelController(authz,repoFactory);
        service = mockedService.constructed().get(0);
    }

    @After
    public void tearDown() {
        mockedAuthzRegistry.close();
        mockedPersistenceContext.close();
        mockedService.close();
    }

    @Test
    public void ensureGetManufacturersAuthorizesAndReturnsRepositoryValues() {
        // Arrange
        final ManufacturerRepository manufacturerRepository = mock(ManufacturerRepository.class);
        final Country country = mock(Country.class);
        final List<Manufacturer> manufacturers = List.of(Manufacturer.create("Rolls-Royce", country));
        when(repoFactory.manufacturers()).thenReturn(manufacturerRepository);
        when(manufacturerRepository.findAll()).thenReturn(manufacturers);

        // Act
        final Iterable<Manufacturer> subject = controller.getManufacturers();

        // Assert
        assertSame(manufacturers, subject);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR);
        verify(manufacturerRepository).findAll();
    }

    @Test
    public void ensureGetFuelSpecificationsAuthorizesAndReturnsAvailableFuels() {
        // Arrange & Act
        final Iterable<FuelSpecification> subject = controller.getFuelSpecifications();

        // Assert
        assertTrue(subject.iterator().hasNext());
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR);
    }

    @Test
    public void ensureCreateEngineModelAuthorizesAndDelegates() {
        // Arrange
        final EngineModel model = mock(EngineModel.class);
        final String manufacturer = manufacturerName();
        when(service.createEngineModel("Trent XWB", manufacturer, EngineMotorizationType.TURBOFAN,
                430000, "JET A-1", 0.78)).thenReturn(model);

        // Act
        final EngineModel subject = controller.createEngineModel("Trent XWB", manufacturer, EngineMotorizationType.TURBOFAN,
                430000, "JET A-1", 0.78);

        // Assert
        assertSame(model, subject);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);

        verify(service).createEngineModel("Trent XWB", manufacturer, EngineMotorizationType.TURBOFAN,
                430000, "JET A-1", 0.78);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCreateEngineModelRejectsBlankNameBeforeAuthorization() {
        // Arrange & Act
        try {
            controller.createEngineModel(" ", manufacturerName(), EngineMotorizationType.TURBOFAN, 430000, "JET A-1", 0.78);
        } finally {
            // Assert
            verify(authz, never()).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);
            verify(service, never()).createEngineModel(any(), any(), any(), anyDouble(), any(), anyDouble());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCreateEngineModelRejectsNullMotorizationBeforeAuthorization() {
        // Arrange & Act
        try {
            controller.createEngineModel("Trent XWB", manufacturerName(), null, 430000, "JET A-1", 0.78);
        } finally {
            // Assert
            verify(authz, never()).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);
            verify(service, never()).createEngineModel(any(), any(), any(), anyDouble(), any(), anyDouble());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCreateEngineModelRejectsBlankFuelBeforeAuthorization() {
        // Arrange & Act
        try {
            controller.createEngineModel("Trent XWB", manufacturerName(), EngineMotorizationType.TURBOFAN, 430000, " ", 0.78);
        } finally {
            // Assert
            verify(authz, never()).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);
            verify(service, never()).createEngineModel(any(), any(), any(), anyDouble(), any(), anyDouble());
        }
    }

    private static String manufacturerName() {
        return "Rolls-Royce";
    }
}
