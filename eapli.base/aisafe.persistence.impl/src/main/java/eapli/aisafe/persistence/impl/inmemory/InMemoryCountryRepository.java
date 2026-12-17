package eapli.aisafe.persistence.impl.inmemory;

import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.countrymanagement.domain.CountryName;
import eapli.aisafe.countrymanagement.repositories.CountryRepository;
import eapli.aisafe.util.TextNormalizer;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.Optional;
import java.util.stream.StreamSupport;

public class InMemoryCountryRepository extends InMemoryDomainRepository<Country, Long>
        implements CountryRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public Optional<Country> findByName(final CountryName name) {
        final String normalized = TextNormalizer.lowerTrim(name.toString());
        return StreamSupport.stream(findAll().spliterator(), false)
                .filter(c -> TextNormalizer.lowerTrim(c.name().toString()).equals(normalized))
                .findFirst();
    }
}
