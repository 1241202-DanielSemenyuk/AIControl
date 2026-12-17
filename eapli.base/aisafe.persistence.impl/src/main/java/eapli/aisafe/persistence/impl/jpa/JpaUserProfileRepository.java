package eapli.aisafe.persistence.impl.jpa;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import eapli.aisafe.Application;
import eapli.aisafe.userprofilemanagement.domain.UserProfile;
import eapli.aisafe.userprofilemanagement.repositories.UserProfileRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;

/**
 * JPA repository implementation for UserProfile aggregate.
 */
class JpaUserProfileRepository extends JpaAutoTxRepository<UserProfile, String, String>
        implements UserProfileRepository {

    public JpaUserProfileRepository(final TransactionalContext autoTx) {
        super(autoTx, "email");
    }

    public JpaUserProfileRepository(final String puname) {
        super(puname, Application.settings().getExtendedPersistenceProperties(), "email");
    }

    @Override
    public Optional<UserProfile> findByEmail(String email) {
        // Create the Map of parameters manually
        final Map<String, Object> params = new HashMap<>();
        params.put("email", EmailAddress.valueOf(email));

        // Call matchOne with the query and the map
        return matchOne("e.email = :email", params);
    }
}
