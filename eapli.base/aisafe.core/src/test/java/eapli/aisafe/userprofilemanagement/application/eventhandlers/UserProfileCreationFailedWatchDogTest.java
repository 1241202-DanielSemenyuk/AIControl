package eapli.aisafe.userprofilemanagement.application.eventhandlers;

import java.util.Set;
import org.mockito.ArgumentMatchers;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.Test;

import eapli.aisafe.usermanagement.domain.UserBuilderHelper;
import eapli.aisafe.usermanagement.domain.events.UserProfileCreationFailedEvent;
import eapli.framework.domain.events.DomainEvent;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;

public class UserProfileCreationFailedWatchDogTest {

    @Test
    public void ensureOnEventDeletesUserWhenProfileCreationFails() {
        // Arrange
        final UserRepository userRepository = mock(UserRepository.class);
        final UserProfileCreationFailedWatchDog subject = new UserProfileCreationFailedWatchDog(userRepository);
        final SystemUser user = validSystemUser();
        final UserProfileCreationFailedEvent event = new UserProfileCreationFailedEvent(user);

        // Act
        subject.onEvent(event);

        // Assert
        verify(userRepository).delete(user);
    }

    @Test
    public void ensureOnEventIgnoresUnrelatedDomainEvents() {
        // Arrange
        final UserRepository userRepository = mock(UserRepository.class);
        final UserProfileCreationFailedWatchDog subject = new UserProfileCreationFailedWatchDog(userRepository);
        final DomainEvent otherEvent = mock(DomainEvent.class);

        // Act
        subject.onEvent(otherEvent);

        // Assert
        verify(userRepository, never()).delete(ArgumentMatchers.any(SystemUser.class));
    }

    private static SystemUser validSystemUser() {
        return UserBuilderHelper.builder()
                .withUsername("failed.profile.user")
                .withPassword("Password1")
                .withName("Failed", "Profile")
                .withEmail("failed.profile.user@email.local")
                .withRoles(Set.of(Role.valueOf("ADMIN")))
                .build();
    }
}
