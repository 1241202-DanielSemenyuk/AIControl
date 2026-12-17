package eapli.aisafe.aircraft.application;

import eapli.aisafe.aircraft.DTO.AircraftDTO;
import eapli.aisafe.aircraft.DTO.AircraftDTOMapper;
import eapli.aisafe.aircraft.repositories.AircraftRepository;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.registeraircraftmodel.DTO.AircraftModelDTO;
import eapli.aisafe.registeraircraftmodel.DTO.AircraftModelMapper;
import eapli.aisafe.registeraircraftmodel.DTO.ManufacturerDTO;
import eapli.aisafe.registeraircraftmodel.DTO.ManufacturerMapper;
import eapli.aisafe.registeraircraftmodel.domain.ModelName;
import java.util.Optional;

/**
 * Controller responsible for orchestrating the listing of an Air Transport Company's fleet.
 * <p>
 * This controller handles UI requests related to fleet listing and filtering (US072).
 * It ensures the user has the required authorization (ATC Collaborator) and
 * automatically filters the fleet based on the company the logged-in collaborator belongs to.
 * It queries the {@link AircraftRepository} directly for this simple listing use case and uses
 * mappers to return Data Transfer Objects (DTOs) instead of Domain Entities, maintaining layer isolation.
 * </p>
 */
public class ListFleetController {

    private final AuthorizationService authz;
    private final AircraftDTOMapper aircraftMapper;

    private final AirTransportCompany atc;
    private final RepositoryFactory repoFactory;
    private final AircraftRepository aircraftRepository;

    /**
     * Constructs the controller using the default application infrastructure.
     * Retrieves the authorization service and repository factory from the framework registries.
     *
     * @throws IllegalStateException if there is no valid session or the user is not an ATC Collaborator.
     */
    public ListFleetController() {
        this(AuthzRegistry.authorizationService(), PersistenceContext.repositories());
    }

    /**
     * Dependency Injection constructor used by the UI and tests.
     * It identifies the Air Transport Company associated with the currently logged-in collaborator
     * and stores that context so every query remains scoped to the collaborator's company.
     *
     * @param authz the authorization service
     * @param repoFactory the repository factory
     */
    public ListFleetController(final AuthorizationService authz, final RepositoryFactory repoFactory) {
        this.authz = authz;
        this.repoFactory = repoFactory;

        final ATCCollaboratorRepository collabRepo = repoFactory.atcCollaborators();

        this.aircraftRepository = repoFactory.aircrafts();
        this.aircraftMapper = new AircraftDTOMapper();

        SystemUser systemUser = this.authz.session().orElseThrow(() -> new IllegalStateException("No valid session found"))
                .authenticatedUser();

        Optional<ATCCollaborator> collabOpt = collabRepo.findByEmail(systemUser.email().toString());
        if (collabOpt.isEmpty()) {
            throw new IllegalStateException("The logged in user is not an ATC Collaborator.");
        }

        this.atc = collabOpt.get().airTransportCompany();
    }

    /**
     * Retrieves all available manufacturers as DTOs for UI selection.
     *
     * @return an Iterable of {@link ManufacturerDTO} representing all manufacturers.
     */
    public Iterable<ManufacturerDTO> getManufacturers() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        ManufacturerMapper mapper = new ManufacturerMapper();
        return mapper.toDTO(repoFactory.manufacturers().findAll());
    }

    /**
     * Retrieves all available aircraft models as DTOs for UI selection.
     *
     * @return an Iterable of {@link AircraftModelDTO} representing all aircraft models.
     */
    public Iterable<AircraftModelDTO> getAircraftModels() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        AircraftModelMapper mapper = new AircraftModelMapper();
        return mapper.toDTO(repoFactory.aircraftModels().findAll());
    }

    /**
     * Lists the fleet of the collaborator's company filtered by a specific aircraft model DTO.
     *
     * @param aircraftModelDTO the DTO representing the selected aircraft model.
     * @return an Iterable of {@link AircraftDTO} matching the criteria.
     * @throws IllegalStateException if the aircraft model DTO is null.
     */
    public Iterable<AircraftDTO> listFleetByModel(AircraftModelDTO aircraftModelDTO) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        if (aircraftModelDTO == null) {
            throw new IllegalStateException("Aircraft model is null.");
        }

        return listFleetByModel(aircraftModelDTO.manufacturerName,aircraftModelDTO.modelName);
    }

    /**
     * Lists the fleet of the collaborator's company filtered by maker and model name.
     * The repository query is executed directly here to keep this listing use case small.
     *
     * @param makerName the name of the manufacturer.
     * @param modelName the name of the aircraft model.
     * @return an Iterable of {@link AircraftDTO} matching the criteria.
     * @throws IllegalStateException if the makerName or modelName is null or empty.
     */
    public Iterable<AircraftDTO> listFleetByModel(String makerName, String modelName) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        if (makerName == null || makerName.isEmpty()) {
            throw new IllegalStateException("Aircraft model is null.");
        }

        if (modelName == null || modelName.isEmpty()) {
            throw new IllegalStateException("Aircraft model is null.");
        }

        return aircraftMapper.toDTO(aircraftRepository.findByCompanyIcaoAndModelName(
                this.atc.icaoCode(), new ManufacturerName(makerName), new ModelName(modelName)));
    }

    /**
     * Lists the fleet of the collaborator's company filtered by maker (manufacturer) name.
     * The repository query is executed directly here to keep this listing use case small.
     *
     * @param makerName the name of the manufacturer.
     * @return an Iterable of {@link AircraftDTO} matching the criteria.
     * @throws IllegalArgumentException if the maker name is null or empty.
     */
    public Iterable<AircraftDTO> listFleetByMaker(String makerName) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        if(makerName == null || makerName.isEmpty()) {
            throw new IllegalArgumentException("Maker name cannot be null or empty.");
        }

        return aircraftMapper.toDTO(aircraftRepository.findByCompanyIcaoAndMakerName(
                this.atc.icaoCode(), new ManufacturerName(makerName)));
    }

    /**
     * Lists the fleet of the collaborator's company filtered by maker using a ManufacturerDTO.
     *
     * @param manufacturerDTO the DTO representing the manufacturer.
     * @return an Iterable of {@link AircraftDTO} matching the criteria.
     * @throws NullPointerException if the manufacturer DTO is null.
     */
    public Iterable<AircraftDTO> listFleetByMaker(ManufacturerDTO manufacturerDTO) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        if (manufacturerDTO == null) {
            throw new NullPointerException("Manufacturer DTO is null");
        }

        return listFleetByMaker(manufacturerDTO.name);
    }

    /**
     * Lists the fleet of the collaborator's company filtered by passenger capacity.
     * The repository query is executed directly here to keep this listing use case small.
     *
     * @param capacity the number of passenger seats.
     * @return an Iterable of {@link AircraftDTO} matching the criteria.
     * @throws IllegalArgumentException if capacity is less than zero.
     */
    public Iterable<AircraftDTO> listFleetByCapacity(int capacity) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        if(capacity < 0) throw new IllegalArgumentException("Capacity must be greater than zero");


        return aircraftMapper.toDTO(aircraftRepository.findByCompanyIcaoAndCapacity(this.atc.icaoCode(), capacity));
    }

    /**
     * Lists the fleet of the collaborator's company filtered by the age of the aircraft.
     * The repository query is executed directly here to keep this listing use case small.
     *
     * @param age the age of the aircraft.
     * @return an Iterable of {@link AircraftDTO} matching the criteria.
     * @throws IllegalArgumentException if age is less than zero.
     */
    public Iterable<AircraftDTO> listFleetByAge(int age) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        if(age < 0) throw new IllegalArgumentException("Age must be greater than zero");

        return aircraftMapper.toDTO(aircraftRepository.findByCompanyIcaoAndAge(this.atc.icaoCode(), age));
    }

    /**
     * Lists the entire fleet of the collaborator's company without any filters.
     * The repository query is executed directly here to keep this listing use case small.
     *
     * @return an Iterable of all {@link AircraftDTO} belonging to the company.
     */
    public Iterable<AircraftDTO> listFleet() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        return aircraftMapper.toDTO(aircraftRepository.getAircraftsPerCompany(this.atc));
    }
}
