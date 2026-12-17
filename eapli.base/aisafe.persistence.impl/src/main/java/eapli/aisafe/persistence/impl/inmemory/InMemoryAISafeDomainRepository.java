package eapli.aisafe.persistence.impl.inmemory;

import eapli.aisafe.usermanagement.domain.AISafeDomain;
import eapli.aisafe.usermanagement.repositories.AISafeDomainRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

/**
 * In-memory repository implementation for valid AISafe internal domains.
 */
public class InMemoryAISafeDomainRepository extends InMemoryDomainRepository<AISafeDomain, String>
        implements AISafeDomainRepository {

    static {
        InMemoryInitializer.init();
    }
}
