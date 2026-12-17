package eapli.aisafe.persistence.impl.jpa;

import eapli.aisafe.Application;
import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.countrymanagement.domain.CountryName;
import eapli.aisafe.countrymanagement.repositories.CountryRepository;
import eapli.aisafe.util.TextNormalizer;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class JpaCountryRepository extends JpaAutoTxRepository<Country, Long, Long>
        implements CountryRepository {

    public JpaCountryRepository(final TransactionalContext autoTx) {
        super(autoTx, "id");
    }

    public JpaCountryRepository(final String puname) {
        super(puname, Application.settings().getExtendedPersistenceProperties(), "id");
    }

    @Override
    public Optional<Country> findByName(final CountryName name) {
        final Map<String, Object> params = new HashMap<>();
        params.put("name", TextNormalizer.lowerTrim(name.toString()));
        return matchOne("lower(e.name.name) = :name", params);
    }
}
