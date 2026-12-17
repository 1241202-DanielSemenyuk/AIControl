package eapli.aisafe.airtransportcompany.repositories;

import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.airtransportcompany.domain.CompanyName;
import eapli.aisafe.airtransportcompany.domain.IATACompanyCode;
import eapli.aisafe.airtransportcompany.domain.ICAOCompanyCode;
import eapli.framework.domain.repositories.DomainRepository;
import eapli.framework.domain.repositories.LockableDomainRepository;

public interface AirTransportCompanyRepository extends DomainRepository<Long, AirTransportCompany>, LockableDomainRepository<Long, AirTransportCompany> {

    boolean verifyCompanyNameUniqueness(CompanyName name);

    boolean verifyIATACodeUniqueness(IATACompanyCode iata);

    boolean verifyICAOCodeUniqueness(ICAOCompanyCode icao);

    boolean verifyVOsUniqueness(CompanyName name, IATACompanyCode iataCode, ICAOCompanyCode icaoCode);
}
