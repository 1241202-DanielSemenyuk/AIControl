package eapli.aisafe.persistence.impl.inmemory;

import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.aircraft.domain.AircraftRegistration;
import eapli.aisafe.aircraft.repositories.AircraftRepository;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import eapli.aisafe.airtransportcompany.domain.ICAOCompanyCode;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.aisafe.registeraircraftmodel.domain.ModelName;

/**
 * In-Memory Implementation of the {@link AircraftRepository}.
 * <p>
 * This class uses RAM (lists/maps) to store and query aircraft data.
 * It is primarily used for testing purposes and development environments
 * to avoid the overhead of a real database. It implements the same interface
 * as the JPA repository, ensuring domain logic can be tested in isolation.
 * </p>
 */
public class InMemoryAircraftRepository extends InMemoryDomainRepository<Aircraft, AircraftRegistration>
        implements AircraftRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public Iterable<Aircraft> getAircraftsPerCompany(final AirTransportCompany company) {
        // Uses the EAPLI framework match method to filter in RAM
        return match(e -> e.company().equals(company));
    }

    @Override
    public Iterable<Aircraft> findByCompanyIcaoAndModelName(ICAOCompanyCode icao, ManufacturerName makerName,
            ModelName modelName) {
        return match(e -> e.company().icaoCode().equals(icao) &&
                e.model().manufacturer().name().equals(makerName) &&
                e.model().modelName().equals(modelName));
    }

    @Override
    public Iterable<Aircraft> findByCompanyIcaoAndMakerName(ICAOCompanyCode icao, ManufacturerName makerName) {
        return match(e -> e.company().icaoCode().equals(icao) &&
                e.model().manufacturer().name().equals(makerName));
    }

    @Override
    public Iterable<Aircraft> findByCompanyIcaoAndCapacity(ICAOCompanyCode icao, int capacity) {
        return match(e -> e.company().icaoCode().equals(icao) &&
                e.cabinConfiguration().totalSeats() == capacity);
    }

    @Override
    public Iterable<Aircraft> findByCompanyIcaoAndAge(ICAOCompanyCode icao, int age) {
        return match(e -> e.company().icaoCode().equals(icao) &&
                e.age() == age);
    }
}
