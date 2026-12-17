package eapli.aisafe.persistence.impl.jpa;

import java.util.ArrayList;
import java.util.List;

import eapli.aisafe.Application;
import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.aircraft.domain.AircraftRegistration;
import eapli.aisafe.aircraft.repositories.AircraftRepository;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;

import java.util.HashMap;
import java.util.Map;

import eapli.aisafe.airtransportcompany.domain.ICAOCompanyCode;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.aisafe.registeraircraftmodel.domain.ModelName;

/**
 * JPA Implementation of the {@link AircraftRepository}.
 * <p>
 * This class uses Java Persistence API (JPA) and JPQL to query the relational database.
 * It provides optimized implementations of the interface methods to retrieve aircraft
 * securely isolated by tenant (Air Transport Company).
 * </p>
 */
public class JpaAircraftRepository extends JpaAutoTxRepository<Aircraft, AircraftRegistration, AircraftRegistration>
        implements AircraftRepository {

    public JpaAircraftRepository(final TransactionalContext autoTx) {
        super(autoTx, "registration");
    }

    public JpaAircraftRepository(final String puname) {
        super(puname, Application.settings().getExtendedPersistenceProperties(), "registration");
    }

    @Override
    public Iterable<Aircraft> getAircraftsPerCompany(final AirTransportCompany company) {
        final Map<String, Object> params = new HashMap<>();
        params.put("company", company);

        return match("e.company = :company", params);
    }

    @Override
    public Iterable<Aircraft> findByCompanyIcaoAndModelName(ICAOCompanyCode icao, ManufacturerName makerName,
            ModelName modelName) {
        final Map<String, Object> params = new HashMap<>();
        params.put("icao", icao);
        params.put("makerName", makerName);
        params.put("modelName", modelName);
        return match(
                "e.company.icaoCode = :icao AND e.model.manufacturer.name = :makerName AND e.model.modelName = :modelName",
                params);
    }

    @Override
    public Iterable<Aircraft> findByCompanyIcaoAndMakerName(ICAOCompanyCode icao, ManufacturerName makerName) {
        final Map<String, Object> params = new HashMap<>();
        params.put("icao", icao);
        params.put("makerName", makerName);
        return match("e.company.icaoCode = :icao AND e.model.manufacturer.name = :makerName", params);
    }

    @Override
    public Iterable<Aircraft> findByCompanyIcaoAndCapacity(ICAOCompanyCode icao, int capacity) {
        final Map<String, Object> params = new HashMap<>();
        params.put("icao", icao);
        params.put("capacity", capacity);

        return match("e.company.icaoCode = :icao AND (e.cabinConfiguration.firstClassSeats + e.cabinConfiguration.businessClassSeats + e.cabinConfiguration.economyClassSeats) = :capacity", params);
    }

    @Override
    public Iterable<Aircraft> findByCompanyIcaoAndAge(ICAOCompanyCode icao, int age) {
        Iterable<Aircraft> allCompanyAircrafts = match("e.company.icaoCode = :icao", Map.of("icao", icao));
        List<Aircraft> filtered = new ArrayList<>();
        for (Aircraft a : allCompanyAircrafts) {
            if (a.age() == age) {
                filtered.add(a);
            }
        }
        return filtered;
    }
}