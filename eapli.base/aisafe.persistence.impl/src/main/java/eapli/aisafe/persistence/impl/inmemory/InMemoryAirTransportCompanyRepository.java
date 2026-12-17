package eapli.aisafe.persistence.impl.inmemory;

import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.airtransportcompany.domain.CompanyName;
import eapli.aisafe.airtransportcompany.domain.IATACompanyCode;
import eapli.aisafe.airtransportcompany.domain.ICAOCompanyCode;
import eapli.aisafe.airtransportcompany.repositories.AirTransportCompanyRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.stream.StreamSupport;

public class InMemoryAirTransportCompanyRepository extends InMemoryDomainRepository<AirTransportCompany, Long>
        implements AirTransportCompanyRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public boolean verifyCompanyNameUniqueness(CompanyName name) {
        return StreamSupport.stream(findAll().spliterator(), false)
                .noneMatch(atc -> atc.name().equals(name));
    }

    @Override
    public boolean verifyIATACodeUniqueness(IATACompanyCode iata) {
        return StreamSupport.stream(findAll().spliterator(), false)
                .noneMatch(atc -> atc.iataCode().equals(iata));
    }

    @Override
    public boolean verifyICAOCodeUniqueness(ICAOCompanyCode icao) {
        return StreamSupport.stream(findAll().spliterator(), false)
                .noneMatch(atc -> atc.icaoCode().equals(icao));
    }

    @Override
    public boolean verifyVOsUniqueness(CompanyName name, IATACompanyCode iataCode, ICAOCompanyCode icaoCode) {
        return verifyCompanyNameUniqueness(name)
                && verifyIATACodeUniqueness(iataCode)
                && verifyICAOCodeUniqueness(icaoCode);
    }
}
