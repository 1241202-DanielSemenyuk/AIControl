package eapli.aisafe.manufacturermanagement.application;

import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.countrymanagement.repositories.CountryRepository;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import eapli.aisafe.manufacturermanagement.repositories.ManufacturerRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.aisafe.util.TextNormalizer;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

/**
 * Controller for registering a new manufacturer.
 */
public class RegisterManufacturerController {

    private final AuthorizationService authz;
    private final RepositoryFactory repoFactory;

    private final ManufacturerService manufacturerService;

    /**
     * Constructs a new RegisterManufacturerController.
     */
    public RegisterManufacturerController() {
        this(AuthzRegistry.authorizationService(), PersistenceContext.repositories());
    }

    public RegisterManufacturerController(final AuthorizationService authz, final RepositoryFactory repoFactory) {
        this.authz = authz;
        this.repoFactory = repoFactory;

        final TransactionalContext tx = repoFactory.newTransactionalContext();

        final ManufacturerRepository manufacturerRepo = repoFactory.manufacturers(tx);
        final CountryRepository countryRepo = repoFactory.countries(tx);

        this.manufacturerService = new ManufacturerService(manufacturerRepo, countryRepo, tx);
    }

    /**
     * Returns all registered countries.
     *
     * @return an iterable of countries.
     */
    public Iterable<Country> getCountries() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR);
        return repoFactory.countries().findAll();
    }

    /**
     * Registers a new manufacturer.
     *
     * @param name        the name of the manufacturer.
     * @param countryName the name of the country.
     * @return the registered manufacturer.
     */
    public Manufacturer registerManufacturer(final String name, final String countryName) {
        validateManufacturerData(name, countryName);
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);

        return manufacturerService.registerManufacturer(name, countryName);
    }

    private void validateManufacturerData(final String name, final String countryName) {
        requireNonBlank(name, "Manufacturer name");
        requireNonBlank(countryName, "Country name");
    }

    private void requireNonBlank(final String value, final String fieldName) {
        if (TextNormalizer.trim(value) == null || TextNormalizer.trim(value).isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty.");
        }
    }
}
