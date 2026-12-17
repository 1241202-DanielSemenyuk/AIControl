package eapli.aisafe.persistence.impl.inmemory;

import eapli.aisafe.airportmanagement.domain.Airport;
import eapli.aisafe.airportmanagement.domain.IATAAirportCode;
import eapli.aisafe.airportmanagement.domain.ICAOAirportCode;
import eapli.aisafe.airportmanagement.repositories.AirportRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.Optional;

public class InMemoryAirportRepository
        extends InMemoryDomainRepository<Airport, Long>
        implements AirportRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public Optional<Airport> findByIata(IATAAirportCode iataCode) {
        return matchOne(e -> e.iata().equals(iataCode));
    }

    @Override
    public Optional<Airport> findByIcao(ICAOAirportCode icaoCode) {
        return matchOne(e -> e.icao().equals(icaoCode));
    }
}
