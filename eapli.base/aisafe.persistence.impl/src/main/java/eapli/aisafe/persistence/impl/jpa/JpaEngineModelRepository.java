package eapli.aisafe.persistence.impl.jpa;

import eapli.aisafe.Application;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.enginemodelmanagement.domain.EngineModelName;
import eapli.aisafe.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aisafe.util.TextNormalizer;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class JpaEngineModelRepository extends JpaAutoTxRepository<EngineModel, Long, Long>
        implements EngineModelRepository {

    public JpaEngineModelRepository(final TransactionalContext autoTx) {
        super(autoTx, "id");
    }

    public JpaEngineModelRepository(final String puname) {
        super(puname, Application.settings().getExtendedPersistenceProperties(), "id");
    }

    @Override
    public Optional<EngineModel> findByNameAndManufacturer(final EngineModelName name, final ManufacturerName manufacturerName) {
        final Map<String, Object> params = new HashMap<>();
        params.put("name", TextNormalizer.lowerTrim(name.toString()));
        params.put("manufacturerName", manufacturerName);
        return matchOne("lower(e.name.name) = :name and e.manufacturer.name = :manufacturerName", params);
    }

    @Override
    public Optional<List<EngineModel>> findByManufacturerId(final ManufacturerName manufacturerName) {
        final Map<String, Object> params = new HashMap<>();
        params.put("manufacturerName", manufacturerName);
        return Optional.ofNullable(match("e.manufacturer.name = :manufacturerName", params));
    }
}
