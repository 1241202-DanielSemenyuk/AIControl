package eapli.aisafe.persistence.impl.jpa;

import eapli.aisafe.Application;
import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.aisafe.manufacturermanagement.repositories.ManufacturerRepository;
import eapli.aisafe.util.TextNormalizer;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class JpaManufacturerRepository extends JpaAutoTxRepository<Manufacturer, Long, Long>
        implements ManufacturerRepository {

    public JpaManufacturerRepository(final TransactionalContext autoTx) {
        super(autoTx, "id");
    }

    public JpaManufacturerRepository(final String puname) {
        super(puname, Application.settings().getExtendedPersistenceProperties(), "id");
    }

    @Override
    public Optional<Manufacturer> findByName(final ManufacturerName name) {
        final Map<String, Object> params = new HashMap<>();
        params.put("name", TextNormalizer.lowerTrim(name.toString()));
        return matchOne("lower(e.name.name) = :name", params);
    }
}
