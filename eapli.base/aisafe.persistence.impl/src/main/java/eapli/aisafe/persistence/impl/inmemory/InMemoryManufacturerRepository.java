package eapli.aisafe.persistence.impl.inmemory;

import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.aisafe.manufacturermanagement.repositories.ManufacturerRepository;
import eapli.aisafe.util.TextNormalizer;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.Optional;
import java.util.stream.StreamSupport;

public class InMemoryManufacturerRepository extends InMemoryDomainRepository<Manufacturer, Long>
        implements ManufacturerRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public Optional<Manufacturer> findByName(final ManufacturerName name) {
        final String normalized = TextNormalizer.lowerTrim(name.toString());
        return StreamSupport.stream(findAll().spliterator(), false)
                .filter(m -> TextNormalizer.lowerTrim(m.name().toString()).equals(normalized))
                .findFirst();
    }
}
