package eapli.aisafe.countrymanagement.repositories;

import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.countrymanagement.domain.CountryName;
import eapli.framework.domain.repositories.DomainRepository;

import java.util.Optional;

/**
 * Repository interface for Country entities.
 */
public interface CountryRepository extends DomainRepository<Long, Country> {

    /**
     * Finds a country by its name.
     *
     * @param name the name to search for.
     * @return an Optional containing the country if found, or empty otherwise.
     */
    Optional<Country> findByName(CountryName name);
}
