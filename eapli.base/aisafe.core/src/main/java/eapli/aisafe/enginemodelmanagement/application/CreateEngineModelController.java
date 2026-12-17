package eapli.aisafe.enginemodelmanagement.application;

import eapli.aisafe.enginemodelmanagement.domain.AvailableFuels;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.enginemodelmanagement.domain.EngineMotorizationType;
import eapli.aisafe.enginemodelmanagement.domain.FuelSpecification;
import eapli.aisafe.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.aisafe.manufacturermanagement.repositories.ManufacturerRepository;
import eapli.aisafe.registeraircraftmodel.DTO.ManufacturerDTO;
import eapli.aisafe.registeraircraftmodel.DTO.ManufacturerMapper;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.aisafe.util.TextNormalizer;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

/**
 * Controller for creating a new engine model.
 */
public class CreateEngineModelController {
    private final AuthorizationService authz;
    private final RepositoryFactory repoFactory;

    private final EngineModelService service;

    /**
     * Constructs a new CreateEngineModelController.
     */

    public CreateEngineModelController(final AuthorizationService authz, final RepositoryFactory repoFactory) {
        this.authz = authz;
        this.repoFactory = repoFactory;

        final var tx = repoFactory.newTransactionalContext();
        final EngineModelRepository repo = repoFactory.engineModels(tx);
        final ManufacturerRepository manufacturerRepo = repoFactory.manufacturers(tx);
        this.service = new EngineModelService(repo, manufacturerRepo, tx);
    }

    /**
     * Returns all registered manufacturers.
     *
     * @return an iterable of manufacturers.
     */
    public Iterable<Manufacturer> getManufacturers() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR);
        return repoFactory.manufacturers().findAll();
    }

    public Iterable<ManufacturerDTO> getManufacturerDTOs() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR);
        return new ManufacturerMapper().toDTO(repoFactory.manufacturers().findAll());
    }

    /**
     * Returns all available fuel specifications.
     *
     * @return an iterable of fuel specifications.
     */
    public Iterable<FuelSpecification> getFuelSpecifications() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR);
        return AvailableFuels.values();
    }

    /**
     * Creates a new engine model.
     *
     * @param name         the name of the engine model.
     * @param manufacturer the name of the manufacturer.
     * @param type         the motorization type.
     * @param power        the power value.
     * @param fuel         the name of the fuel.
     * @param efficiency   the efficiency value.
     * @return the created engine model.
     */
    public EngineModel createEngineModel(final String name, final String manufacturer,
            final EngineMotorizationType type,
            final double power, final String fuel, final double efficiency) {

        validateEngineModelData(name, manufacturer, type, fuel);
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);

        return service.createEngineModel(name, manufacturer, type, power, fuel, efficiency);
    }

    private void validateEngineModelData(final String name, final String manufacturer,
            final EngineMotorizationType type,
            final String fuel) {
        requireNonBlank(name, "Engine model name");
        if (manufacturer == null) {
            throw new IllegalArgumentException("Manufacturer cannot be null.");
        }
        requireNonBlank(manufacturer, "Manufacturer");
        if (type == null) {
            throw new IllegalArgumentException("Motorization type cannot be null.");
        }
        requireNonBlank(fuel, "Fuel specification");
    }

    private void requireNonBlank(final String value, final String fieldName) {
        if (TextNormalizer.trim(value) == null || TextNormalizer.trim(value).isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty.");
        }
    }
}
