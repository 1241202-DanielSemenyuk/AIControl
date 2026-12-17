package eapli.aisafe.persistence.impl.inmemory;

import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.enginemodelmanagement.domain.EngineModelName;
import eapli.aisafe.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.aisafe.util.TextNormalizer;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

public class InMemoryEngineModelRepository extends InMemoryDomainRepository<EngineModel, Long>
        implements EngineModelRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public Optional<EngineModel> findByNameAndManufacturer(final EngineModelName name, final ManufacturerName manufacturerName) {
        final String normalized = TextNormalizer.lowerTrim(name.toString());
        return StreamSupport.stream(findAll().spliterator(), false)
                .filter(model -> TextNormalizer.lowerTrim(model.name().toString()).equals(normalized)
                        && model.manufacturer().name().equals(manufacturerName))
                .findFirst();
    }

    @Override
    public Optional<List<EngineModel>> findByManufacturerId(final ManufacturerName manufacturerName) {
        return Optional.of(StreamSupport.stream(findAll().spliterator(), false)
                .filter(model -> model.manufacturer().name().equals(manufacturerName))
                .toList());
    }
}
