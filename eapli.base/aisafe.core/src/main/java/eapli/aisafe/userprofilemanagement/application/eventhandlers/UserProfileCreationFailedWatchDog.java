package eapli.aisafe.userprofilemanagement.application.eventhandlers;

import java.util.Objects;

import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import eapli.aisafe.usermanagement.domain.events.UserProfileCreationFailedEvent;
import eapli.framework.domain.events.DomainEvent;
import eapli.framework.infrastructure.pubsub.EventHandler;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;

public class UserProfileCreationFailedWatchDog implements EventHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserProfileCreationFailedWatchDog.class);
    private final UserRepository userRepository;

    public UserProfileCreationFailedWatchDog() {
        this(PersistenceContext.repositories().users());
    }

    UserProfileCreationFailedWatchDog(final UserRepository userRepository) {
        this.userRepository = Objects.requireNonNull(userRepository, "User repository is required");
    }

    @Override
    public void onEvent(final DomainEvent domainEvent) {
        if (!(domainEvent instanceof UserProfileCreationFailedEvent)) {
            return;
        }

        final UserProfileCreationFailedEvent event = (UserProfileCreationFailedEvent) domainEvent;
        try {
            userRepository.delete(event.systemUser());
        } catch (final Exception e) {
            LOGGER.error("Unable to delete user after profile creation failed event", e);
        }
    }
}
