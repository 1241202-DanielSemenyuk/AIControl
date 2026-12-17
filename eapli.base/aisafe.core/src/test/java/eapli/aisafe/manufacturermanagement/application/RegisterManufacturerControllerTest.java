package eapli.aisafe.manufacturermanagement.application;

import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.countrymanagement.repositories.CountryRepository;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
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
import static org.mockito.Mockito.*;

public class RegisterManufacturerControllerTest {

    private AuthorizationService authz;
    private RepositoryFactory repoFactory;
    private ManufacturerService service;
    private RegisterManufacturerController controller;

    private MockedStatic<AuthzRegistry> mockedAuthzRegistry;
    private MockedStatic<PersistenceContext> mockedPersistenceContext;
    private MockedConstruction<ManufacturerService> mockedService;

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
        when(repoFactory.manufacturers(tx)).thenReturn(mock(ManufacturerRepository.class));
        when(repoFactory.countries(tx)).thenReturn(mock(CountryRepository.class));

        mockedService = mockConstruction(ManufacturerService.class);

        controller = new RegisterManufacturerController();
        service = mockedService.constructed().get(0);
    }

    @After
    public void tearDown() {
        mockedAuthzRegistry.close();
        mockedPersistenceContext.close();
        mockedService.close();
    }

    @Test
    public void ensureGetCountriesAuthorizesAndReturnsRepositoryValues() {
        // Arrange
        final CountryRepository countryRepository = mock(CountryRepository.class);
        final List<Country> countries = List.of(Country.create("PT", "Portugal"));
        when(repoFactory.countries()).thenReturn(countryRepository);
        when(countryRepository.findAll()).thenReturn(countries);

        // Act
        final Iterable<Country> subject = controller.getCountries();

        // Assert
        assertSame(countries, subject);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR);
        verify(countryRepository).findAll();
    }

    @Test
    public void ensureRegisterManufacturerAuthorizesAndDelegates() {
        // Arrange
        final Country country = mock(Country.class);
        final Manufacturer manufacturer = Manufacturer.create("Rolls-Royce", country);
        when(service.registerManufacturer("Rolls-Royce", "Portugal")).thenReturn(manufacturer);

        // Act
        final Manufacturer subject = controller.registerManufacturer("Rolls-Royce", "Portugal");

        // Assert
        assertSame(manufacturer, subject);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);

        verify(service).registerManufacturer("Rolls-Royce", "Portugal");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureRegisterManufacturerRejectsBlankNameBeforeAuthorization() {
        // Arrange & Act
        try {
            controller.registerManufacturer(" ", "Portugal");
        } finally {
            // Assert
            verify(authz, never()).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);
            verify(service, never()).registerManufacturer(" ", "Portugal");
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureRegisterManufacturerRejectsNullCountryBeforeAuthorization() {
        // Arrange & Act
        try {
            controller.registerManufacturer("Rolls-Royce", null);
        } finally {
            // Assert
            verify(authz, never()).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);
            verify(service, never()).registerManufacturer("Rolls-Royce", null);
        }
    }
}
