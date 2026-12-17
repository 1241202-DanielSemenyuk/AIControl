package eapli.aisafe.persistence.impl.jpa;

import eapli.aisafe.Application;
import eapli.aisafe.usermanagement.domain.AISafeDomain;
import eapli.aisafe.usermanagement.repositories.AISafeDomainRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;

/**
 * JPA repository implementation for AISafe internal domains.
 */
class JpaAISafeDomainRepository extends JpaAutoTxRepository<AISafeDomain, String, String>
        implements AISafeDomainRepository {

    public JpaAISafeDomainRepository(final TransactionalContext autoTx) {
        super(autoTx, "domain");
    }

    public JpaAISafeDomainRepository(final String puname) {
        super(puname, Application.settings().getExtendedPersistenceProperties(), "domain");
    }
}
