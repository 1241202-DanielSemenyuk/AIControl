package eapli.aisafe.persistence.impl.jpa;

import eapli.aisafe.Application;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.airtransportcompany.domain.CompanyName;
import eapli.aisafe.airtransportcompany.domain.IATACompanyCode;
import eapli.aisafe.airtransportcompany.domain.ICAOCompanyCode;
import eapli.aisafe.airtransportcompany.repositories.AirTransportCompanyRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import jakarta.persistence.TypedQuery;

public class JpaAirTransportCompanyRepository extends JpaAutoTxRepository<AirTransportCompany, Long, Long>
        implements AirTransportCompanyRepository {
    public JpaAirTransportCompanyRepository(final TransactionalContext autoTx) {super(autoTx, "id");
    }
    public JpaAirTransportCompanyRepository(final String name) {
        super(name, Application.settings().getExtendedPersistenceProperties(),"id");
    }

    @Override
    public boolean verifyCompanyNameUniqueness(CompanyName name) {
        final TypedQuery<Long> query = createQuery(
                "SELECT COUNT(a) FROM AirTransportCompany a WHERE a.name = :name",
                Long.class);
        query.setParameter("name", name);
        return query.getSingleResult() == 0;
    }

    @Override
    public boolean verifyIATACodeUniqueness(IATACompanyCode iata) {
        final TypedQuery<Long> query = createQuery(
                "SELECT COUNT(a) FROM AirTransportCompany a WHERE a.iataCode = :iata",
                Long.class);
        query.setParameter("iata", iata);
        return query.getSingleResult() == 0;
    }

    @Override
    public boolean verifyICAOCodeUniqueness(ICAOCompanyCode icao) {
        final TypedQuery<Long> query = createQuery(
                "SELECT COUNT(a) FROM AirTransportCompany a WHERE a.icaoCode = :icao",
                Long.class);
        query.setParameter("icao", icao);
        return query.getSingleResult() == 0;
    }

    @Override
    public boolean verifyVOsUniqueness(CompanyName name, IATACompanyCode iataCode, ICAOCompanyCode icaoCode) {
        return verifyCompanyNameUniqueness(name)
                && verifyIATACodeUniqueness(iataCode)
                && verifyICAOCodeUniqueness(icaoCode);
    }


}
