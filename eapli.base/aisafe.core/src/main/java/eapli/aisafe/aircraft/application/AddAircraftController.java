package eapli.aisafe.aircraft.application;

import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.aircraft.domain.service.AircraftRegistrationService;
import eapli.aisafe.aircraft.repositories.AircraftRepository;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.countrymanagement.repositories.CountryRepository;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.time.LocalDate;

@UseCaseController
public class AddAircraftController {

    private final AuthorizationService authz;
    private final AirCraftModelRepository modelRepo;
    private final CountryRepository countryRepo;
    private final ATCCollaboratorRepository collabRepo;

    private final AircraftRegistrationService registrationService;

    public AddAircraftController() {
        this.authz = AuthzRegistry.authorizationService();
        this.modelRepo = PersistenceContext.repositories().aircraftModels();
        this.countryRepo = PersistenceContext.repositories().countries();
        this.collabRepo = PersistenceContext.repositories().atcCollaborators();

        // Initialize the domain service by supplying the real aircraft repository
        this.registrationService = new AircraftRegistrationService(PersistenceContext.repositories().aircrafts());
    }

    public AddAircraftController(final AuthorizationService authz,
                                 final AircraftRepository aircraftRepo,
                                 final ATCCollaboratorRepository collabRepo,
                                 final AirCraftModelRepository modelRepo,
                                 final CountryRepository countryRepo) {
        this.authz = authz;
        this.modelRepo = modelRepo;
        this.countryRepo = countryRepo;
        this.collabRepo = collabRepo;

        this.registrationService = new AircraftRegistrationService(aircraftRepo);
    }
    /**
     * Resolves the Air Transport Company of the currently authenticated ATC Collaborator (AC1).
     *
     * @return the resolved AirTransportCompany
     * @throws IllegalStateException if the session is invalid or the user is not a valid collaborator
     */
    private AirTransportCompany resolveCompanyContext() {
        final SystemUser currentUser = authz.session()
                .orElseThrow(() -> new IllegalStateException("No active session found."))
                .authenticatedUser();

        final String email = currentUser.email().toString();

        final ATCCollaborator collaborator = collabRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("The authenticated user is not registered as a valid ATC Collaborator."));

        return collaborator.airTransportCompany();
    }

    /**
     * Adds a new Aircraft to the company's fleet.
     * Orchestrates the process by delegating to the Domain Service.
     */
    public Aircraft addAircraft(final String registration, final int firstClassSeats, final int businessClassSeats,
                                final int economyClassSeats, final LocalDate mfgDate, final AircraftModel model,
                                final EngineModel engine, final Country country) {

        // 1. Authorization Check
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        // 2. Context Resolution (AC1)
        final AirTransportCompany company = resolveCompanyContext();

        // 3. Delegation to Domain Service (Ensures global invariants AC3 and orchestration)
        // The controller no longer performs saves, instantiates factories, or validates registrations.
        // All of these responsibilities now belong to the Domain Service.
        return registrationService.registerAircraft(registration, company, model, engine, country,
                firstClassSeats, businessClassSeats, economyClassSeats, mfgDate);
    }

    /**
     * Lists all available Aircraft Models.
     *
     * @return an iterable of AircraftModel
     */
    public Iterable<AircraftModel> getAvailableModels() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        return modelRepo.findAll();
    }

    /**
     * Lists all available Countries.
     *
     * @return an iterable of Country
     */
    public Iterable<Country> getAvailableCountries() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        return countryRepo.findAll();
    }

    /**
     * Returns the compatible engines strictly for the selected Aircraft Model.
     * Respects the Information Expert pattern by asking the model directly instead of querying the DB.
     *
     * @param model the selected AircraftModel
     * @return an iterable of compatible EngineModel
     */
    public Iterable<EngineModel> getCompatibleEnginesForModel(final AircraftModel model) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        if (model == null) {
            throw new IllegalArgumentException("Aircraft Model cannot be null.");
        }
        return model.compatibleEngines();
    }
}