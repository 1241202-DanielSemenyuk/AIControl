package eapli.aisafe.persistence.impl.jpa;

import eapli.aisafe.Application;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;

import java.util.HashMap;
import java.util.Map;

public class JPAAircraftModelRepository extends JpaAutoTxRepository<AircraftModel, Long, Long> implements AirCraftModelRepository {

    public JPAAircraftModelRepository(final TransactionalContext autoTx) {
        super(autoTx, "modelID");
    }

    public JPAAircraftModelRepository(final String name) {
        super(name, Application.settings().getExtendedPersistenceProperties(), "modelID");
    }

    @Override
    public boolean isUniqueCombination(String name, String manufacturer) {
        final Map<String, Object> params = new HashMap<>();
        params.put("modelName", name);
        params.put("manufacturer", manufacturer);
        return matchOne("e.modelName.modelName = :modelName and lower(e.manufacturer.name.name) = lower(:manufacturer)", params).isEmpty();
    }

    @Override
    public Iterable<AircraftModel> findAllByIds(Iterable<Long> ids) {
        final Map<String, Object> params = new HashMap<>();
        if (!ids.iterator().hasNext()) {
            return new java.util.ArrayList<>();
        }
        if (ids instanceof java.util.Collection) {
            params.put("ids", ids);
        } else {
            java.util.List<Long> idList = new java.util.ArrayList<>();
            ids.forEach(idList::add);
            params.put("ids", idList);
        }
        return match("e.modelID IN :ids", params);
    }
}
