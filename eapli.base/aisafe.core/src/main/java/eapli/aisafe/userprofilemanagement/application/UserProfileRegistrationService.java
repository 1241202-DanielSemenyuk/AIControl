package eapli.aisafe.userprofilemanagement.application;

import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.userprofilemanagement.domain.UserProfile;
import eapli.aisafe.userprofilemanagement.domain.UserProfileFactory;
import eapli.aisafe.userprofilemanagement.repositories.UserProfileRepository;
import eapli.aisafe.usermanagement.domain.events.UserProfileCreationFailedEvent;
import eapli.aisafe.usermanagement.domain.events.UserRegisteredEvent;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.pubsub.EventPublisher;

/**
 * Application service responsible for registering a UserProfile.
 * Runs in a separate transactional context, typically triggered by a domain event
 * after a SystemUser is successfully created.
 */
public class UserProfileRegistrationService {

    private final UserProfileFactory profileFactory;
    private final EventPublisher dispatcher;
    private final TransactionalContext tx;
    private final UserProfileRepository repository;

    /**
     * Default constructor.
     * Initializes with the default UserProfileFactory and InProcessPubSub dispatcher.
     */
    public UserProfileRegistrationService(final TransactionalContext tx,final EventPublisher dispatcher, UserProfileRepository profileRepository) {

        this.profileFactory = new UserProfileFactory();
        this.dispatcher = dispatcher;
        this.repository = profileRepository;
        this.tx = tx;
    }


    /**
     * Registers a new UserProfile based on the given UserRegisteredEvent.
     * Starts a new transaction, ensures the user profile does not already exist,
     * and persists it. Publishes an error event upon failure.
     *
     * @param event the domain event containing the registration details
     * @return the saved UserProfile
     * @throws IllegalStateException if the underlying SystemUser does not exist
     */
    public UserProfile register(final UserRegisteredEvent event) {

        tx.beginTransaction();
        try {
            final SystemUser systemUser = event.systemUser();
            if (systemUser == null) {
                throw new IllegalStateException("Framework user must exist before profile creation");
            }

            final String email = systemUser.email().toString();
            final UserProfile existing = repository.findByEmail(email).orElse(null);
            if (existing != null) {
                throw new IllegalStateException("User profile already exists for email: " + email);
            }

            final UserProfile userProfile = profileFactory.create(
                    systemUser,
                    event.phone(),
                    event.skillAssessments(),
                    event.securityClearanceDate());

            final UserProfile saved = repository.save(userProfile);
            tx.commit();
            return saved;

        } catch (final Exception e) {
            tx.rollback();
            dispatcher.publish(new UserProfileCreationFailedEvent(event.systemUser()));
            throw e;
        } finally {
            tx.close();
        }
    }
}
