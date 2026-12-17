package eapli.aisafe.airportmanagement.application;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.airportmanagement.domain.*;
import eapli.aisafe.airportmanagement.repositories.AirportRepository;
import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.countrymanagement.repositories.CountryRepository;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

/**
 * Controller for US052 - Create an Airport.
 */
@UseCaseController
public class CreateAirportController {

    private final AuthorizationService authz;
    private final AirportRepository airportRepo;
    private final AirControlAreaRepository acaRepo;
    private final CountryRepository countryRepo;

    /**
     * Constructor with Dependency Injection.
     */
    public CreateAirportController(final AuthorizationService authz,
                                   final AirportRepository airportRepo,
                                   final AirControlAreaRepository acaRepo,
                                   final CountryRepository countryRepo) {
        this.authz = authz;
        this.airportRepo = airportRepo;
        this.acaRepo = acaRepo;
        this.countryRepo = countryRepo;
    }

    /**
     * Default constructor.
     * The controller fetches the real infrastructure from the Global Factories through the PersistenceContext.
     */
    public CreateAirportController() {
        this.authz = AuthzRegistry.authorizationService();
        this.airportRepo = PersistenceContext.repositories().airports();
        this.acaRepo = PersistenceContext.repositories().airControlAreas();
        this.countryRepo = PersistenceContext.repositories().countries();
    }

    /**
     * Allows the UI to list all available Countries.
     */
    public Iterable<Country> getAvailableCountries() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);
        return this.countryRepo.findAll();
    }

    /**
     * Allows the UI to list all available Air Control Areas.
     */
    public Iterable<AirControlArea> getAvailableAirControlAreas() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);
        return this.acaRepo.findAll();
    }

    /**
     * Validates the IATA code structure and checks for global uniqueness.
     * Used for fail-fast UI input.
     */
    public void validateIata(final String iata) {
        // 1. Validates structural rules (e.g., exactly 3 letters) by instantiating the Value Object
        IATAAirportCode code = new IATAAirportCode(iata);

        // 2. Validates business rule (Global uniqueness)
        if (airportRepo.findByIata(code).isPresent()) {
            throw new IllegalArgumentException("An airport with the IATA code already exists: " + iata);
        }
    }

    /**
     * Validates the ICAO code structure and checks for global uniqueness.
     * Used for fail-fast UI input.
     */
    public void validateIcao(final String icao) {
        ICAOAirportCode code = new ICAOAirportCode(icao);

        if (airportRepo.findByIcao(code).isPresent()) {
            throw new IllegalArgumentException("An airport with the ICAO code already exists: " + icao);
        }
    }

    public void validateAirportName(final String name) {
        new AirportName(name);
    }

    public void validateCountryId(final Long countryId) {
        if (countryId == null) {
            throw new IllegalArgumentException("Country id cannot be null.");
        }

        if (countryRepo.ofIdentity(countryId).isEmpty()) {
            throw new IllegalArgumentException("There is no Country with the ID: " + countryId);
        }
    }

    public void validateTown(final String townName, final Long countryId) {
        new Town(townName, countryId);
    }

    public void validateCoordinates(final double latitude, final double longitude, final double elevation) {
        new Coordinates(latitude, longitude, elevation);
    }

    public Airport createAirport(final String name, final String iata, final String icao,
                                 final double latitude, final double longitude, final double elevation,
                                 final String townName, final Long countryId, final Long acaId) {

        // 0. Verify Authorizations (Fail-Fast)
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);

        // 1. Get the actual Air Control Area (ACA) through the Repository
        AirControlArea aca = acaRepo.ofIdentity(acaId).orElseThrow(() ->
                new IllegalArgumentException("There is no Air Control Area with the ID: " + acaId));

        // 1.5 Check if IATA or ICAO already exist (Business Rule)
        // These will throw an IllegalArgumentException if validation fails.
        validateIata(iata);
        validateIcao(icao);

        // 1.6 Validate remaining inputs fail-fast
        validateAirportName(name);
        validateCountryId(countryId);
        validateTown(townName, countryId);
        validateCoordinates(latitude, longitude, elevation);

        // 2. Use the Factory to create the Airport with all validated rules
        AirportFactory factory = new AirportFactory();
        Airport newAirport = factory.withData(name, iata, icao, latitude, longitude, elevation, townName, countryId)
                .linkedTo(aca)
                .build();

        // 3. Save to the database
        return airportRepo.save(newAirport);
    }
}