package eapli.aisafe.manufacturermanagement.repositories;

import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.framework.domain.repositories.DomainRepository;

import java.util.Optional;

/**
 * Repository interface for Manufacturer entities.
 */
public interface ManufacturerRepository extends DomainRepository<Long, Manufacturer> {

    /**
     * Finds a manufacturer by its name.
     *
     * @param name the name to search for.
     * @return an Optional containing the manufacturer if found, or empty otherwise.
     */
    Optional<Manufacturer> findByName(ManufacturerName name);
}
