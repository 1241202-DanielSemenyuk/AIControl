package eapli.aisafe.enginemodelmanagement.repositories;

import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.enginemodelmanagement.domain.EngineModelName;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.framework.domain.repositories.DomainRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for EngineModel entities.
 */
public interface EngineModelRepository extends DomainRepository<Long, EngineModel> {

    /**
     * Finds an engine model by its name and manufacturer ID.
     *
     * @param name           the name to search for.
     * @param manufacturerName the manufacturer name to search for.
     * @return an Optional containing the engine model if found, or empty otherwise.
     */
    Optional<EngineModel> findByNameAndManufacturer(EngineModelName name, ManufacturerName manufacturerName);

    Optional<List<EngineModel>> findByManufacturerId(ManufacturerName manufacturerName);

}
