package eapli.aisafe.userprofilemanagement.application.eventhandlers;

import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.userprofilemanagement.application.UserProfileRegistrationService;
import eapli.aisafe.userprofilemanagement.domain.UserProfile;
import eapli.aisafe.usermanagement.domain.events.UserRegisteredEvent;
import eapli.aisafe.userprofilemanagement.repositories.UserProfileRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.pubsub.EventPublisher;
import eapli.framework.infrastructure.pubsub.impl.inprocess.service.InProcessPubSub;

/**
 * Event reaction controller that creates the business profile after identity
 * creation.
 */
public class AddUserProfileOnUserRegisteredController {

    private final TransactionalContext tx;
    private final EventPublisher eventPublisher;
    private final UserProfileRepository userProfileRepository;

    public AddUserProfileOnUserRegisteredController() {
        this.tx = PersistenceContext.repositories().newTransactionalContext();
        this.eventPublisher = InProcessPubSub.publisher();
        this.userProfileRepository = PersistenceContext.repositories().userProfiles(tx);
    }

    AddUserProfileOnUserRegisteredController(final TransactionalContext tx, final EventPublisher eventPublisher,
            final UserProfileRepository userProfileRepository) {
        this.tx = tx;
        this.eventPublisher = eventPublisher;
        this.userProfileRepository = userProfileRepository;
    }
    /**
     * Creates and persists a UserProfile based on the provided registration event.
     *
     * @param event the event containing registration data
     * @return the created UserProfile
     */
    public UserProfile addUserProfile(final UserRegisteredEvent event) {
        final UserProfileRegistrationService userProfileRegistrationSvc = new UserProfileRegistrationService(tx,
                eventPublisher, userProfileRepository);
        return userProfileRegistrationSvc.register(event);
    }
}
