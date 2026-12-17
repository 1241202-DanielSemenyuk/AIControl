package eapli.aisafe.airportmanagement.repositories;

import eapli.aisafe.airportmanagement.domain.Airport;
import eapli.aisafe.airportmanagement.domain.IATAAirportCode;
import eapli.aisafe.airportmanagement.domain.ICAOAirportCode;
import eapli.framework.domain.repositories.DomainRepository;
import java.util.Optional;

public interface AirportRepository extends DomainRepository<Long, Airport> {
    Optional<Airport> findByIata(IATAAirportCode iataCode);
    Optional<Airport> findByIcao(ICAOAirportCode icaoCode);
}
