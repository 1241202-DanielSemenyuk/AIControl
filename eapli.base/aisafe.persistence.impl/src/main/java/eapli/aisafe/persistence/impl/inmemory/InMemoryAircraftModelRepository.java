package eapli.aisafe.persistence.impl.inmemory;

import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.Optional;

public class InMemoryAircraftModelRepository
        extends InMemoryDomainRepository<AircraftModel,Long>
        implements AirCraftModelRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public boolean isUniqueCombination(String name, String manufacturer) {
        return data().values().stream()
                .noneMatch(model -> model.modelName().value().equals(name) &&
                                    model.manufacturer().toString().equals(manufacturer));
    }

    @Override
    public Iterable<AircraftModel> findAllByIds(Iterable<Long> ids) {
        java.util.List<AircraftModel> result = new java.util.ArrayList<>();
        for (Long id : ids) {
            data().values().stream()
                    .filter(model -> model.identity().equals(id))
                    .findFirst()
                    .ifPresent(result::add);
        }
        return result;
    }

    @Override
    public Optional<AircraftModel> ofIdentity(Long id) {
        return Optional.empty();
    }

    @Override
    public void deleteOfIdentity(Long entityId) {

    }
}
