package eapli.aisafe.userprofilemanagement.repositories;

import java.util.Optional;

import eapli.aisafe.userprofilemanagement.domain.UserProfile;
import eapli.framework.domain.repositories.DomainRepository;

/**
 * Repository abstraction for the UserProfile aggregate.
 */
public interface UserProfileRepository extends DomainRepository<String, UserProfile> {

    Optional<UserProfile> findByEmail(String email);
}
