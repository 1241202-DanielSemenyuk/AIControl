package eapli.aisafe.persistence.impl.jpa;

import eapli.aisafe.airportmanagement.domain.Airport;
import eapli.aisafe.airportmanagement.domain.IATAAirportCode;
import eapli.aisafe.airportmanagement.domain.ICAOAirportCode;
import eapli.aisafe.airportmanagement.repositories.AirportRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import eapli.aisafe.Application;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class JpaAirportRepository
        extends JpaAutoTxRepository<Airport, Long, Long>
        implements AirportRepository {

    public JpaAirportRepository(final TransactionalContext autoTx) {
        super(autoTx, "id");
    }

    public JpaAirportRepository(final String puname) {
        super(puname, Application.settings().getExtendedPersistenceProperties(), "id");
    }

    @Override
    public Optional<Airport> findByIata(IATAAirportCode iataCode) {
        final Map<String, Object> params = new HashMap<>();
        params.put("code", iataCode);
        return matchOne("e.iata = :code", params);
    }

    @Override
    public Optional<Airport> findByIcao(ICAOAirportCode icaoCode) {
        final Map<String, Object> params = new HashMap<>();
        params.put("code", icaoCode);
        return matchOne("e.icao = :code", params);
    }
}
