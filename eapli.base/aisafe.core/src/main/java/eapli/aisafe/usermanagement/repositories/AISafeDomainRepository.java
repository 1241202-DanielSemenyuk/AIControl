package eapli.aisafe.usermanagement.repositories;

import java.util.Optional;

import eapli.aisafe.usermanagement.domain.AISafeDomain;
import eapli.framework.domain.repositories.DomainRepository;

/**
 * Repository abstraction for valid AISafe email domains.
 */
public interface AISafeDomainRepository extends DomainRepository<String, AISafeDomain> {

    default boolean containsDomain(final String domain) {
        return findByDomain(domain).isPresent();
    }

    default Optional<AISafeDomain> findByDomain(final String domain) {
        return ofIdentity(AISafeDomain.normalize(domain));
    }
}
