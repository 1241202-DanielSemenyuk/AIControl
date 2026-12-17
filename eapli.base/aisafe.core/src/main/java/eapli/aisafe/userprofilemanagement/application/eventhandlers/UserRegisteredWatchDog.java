package eapli.aisafe.userprofilemanagement.application.eventhandlers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import eapli.aisafe.usermanagement.domain.events.UserRegisteredEvent;
import eapli.framework.domain.events.DomainEvent;
import eapli.framework.infrastructure.pubsub.EventHandler;

/**
 * Watchdog that reacts to {@link UserRegisteredEvent} and creates the business
 * profile aggregate.
 */
public class UserRegisteredWatchDog implements EventHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserRegisteredWatchDog.class);

    /**
     * Handles the domain event if it is a UserRegisteredEvent.
     * Invokes the controller to create a corresponding UserProfile.
     *
     * @param domainEvent the domain event that was published
     */
    @Override
    public void onEvent(final DomainEvent domainEvent) {
        if (!(domainEvent instanceof UserRegisteredEvent)) {
            return;
        }

        final UserRegisteredEvent event = (UserRegisteredEvent) domainEvent;
        final AddUserProfileOnUserRegisteredController controller = new AddUserProfileOnUserRegisteredController();

        try {
            // Keep event reaction isolated from the registration request thread.
            controller.addUserProfile(event);
        } catch (final IllegalStateException e) {
            LOGGER.warn("Unable to create user profile after user registration event: {}", e.getMessage());
        } catch (final Exception e) {
            LOGGER.error("Unable to create user profile after user registration event", e);
        }
    }
}
