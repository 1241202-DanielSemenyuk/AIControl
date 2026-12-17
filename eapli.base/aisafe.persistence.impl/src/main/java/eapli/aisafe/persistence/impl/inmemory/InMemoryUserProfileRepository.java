package eapli.aisafe.persistence.impl.inmemory;

import java.util.Optional;

import eapli.aisafe.userprofilemanagement.domain.UserProfile;
import eapli.aisafe.userprofilemanagement.repositories.UserProfileRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

/**
 * In-memory repository implementation for UserProfile aggregate.
 */
public class InMemoryUserProfileRepository extends InMemoryDomainRepository<UserProfile, String>
        implements UserProfileRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public Optional<UserProfile> findByEmail(final String email) {
        return matchOne(e -> e.identity().equalsIgnoreCase(email));
    }
}
