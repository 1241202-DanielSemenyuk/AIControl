package eapli.aisafe.userprofilemanagement.application.eventhandlers;

import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;

import eapli.aisafe.userprofilemanagement.domain.UserProfile;
import eapli.aisafe.userprofilemanagement.repositories.UserProfileRepository;
import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;
import eapli.aisafe.usermanagement.domain.UserBuilderHelper;
import eapli.aisafe.usermanagement.domain.events.UserProfileCreationFailedEvent;
import eapli.aisafe.usermanagement.domain.events.UserRegisteredEvent;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.pubsub.EventPublisher;
import org.junit.Test;

public class AddUserProfileOnUserRegisteredControllerTest {

    @Test
    public void ensureAddUserProfileDelegatesToRegistrationServiceFlow() {
        // Arrange
        final TransactionalContext tx = mock(TransactionalContext.class);
        final EventPublisher eventPublisher = mock(EventPublisher.class);
        final UserProfileRepository repository = mock(UserProfileRepository.class);
        final UserProfile saved = mock(UserProfile.class);
        final UserRegisteredEvent event = validEvent();

        when(repository.findByEmail(event.systemUser().email().toString())).thenReturn(Optional.empty());
        when(repository.save(any(UserProfile.class))).thenReturn(saved);

        final AddUserProfileOnUserRegisteredController subject =
                new AddUserProfileOnUserRegisteredController(tx, eventPublisher, repository);

        // Act
        final UserProfile result = subject.addUserProfile(event);

        // Assert
        assertSame(saved, result);
        verify(tx).beginTransaction();
        verify(tx).commit();
        verify(tx).close();
    }

    @Test(expected = IllegalStateException.class)
    public void ensureAddUserProfilePropagatesServiceErrors() {
        // Arrange
        final TransactionalContext tx = mock(TransactionalContext.class);
        final EventPublisher eventPublisher = mock(EventPublisher.class);
        final UserProfileRepository repository = mock(UserProfileRepository.class);
        final UserRegisteredEvent event = validEvent();

        when(repository.findByEmail(event.systemUser().email().toString())).thenReturn(Optional.empty());
        doThrow(new IllegalStateException("db failure")).when(repository).save(any(UserProfile.class));

        final AddUserProfileOnUserRegisteredController subject =
                new AddUserProfileOnUserRegisteredController(tx, eventPublisher, repository);

        try {
            // Act
            subject.addUserProfile(event);
        } finally {
            // Assert
            verify(tx).beginTransaction();
            verify(tx).rollback();
            verify(tx).close();
            verify(eventPublisher).publish(any(UserProfileCreationFailedEvent.class));
        }
    }

    private static UserRegisteredEvent validEvent() {
        return new UserRegisteredEvent(validSystemUser(), "+351912345678",
                Collections.singletonList(new SkillAssessmentDTO("IFR", LocalDate.now().minusYears(1))),
                LocalDate.now().plusDays(1));
    }

    private static SystemUser validSystemUser() {
        return UserBuilderHelper.builder()
                .withUsername("controller.profile")
                .withPassword("Password1")
                .withName("Controller", "Profile")
                .withEmail("controller.profile@email.local")
                .withRoles(Set.of(Role.valueOf("ADMIN")))
                .build();
    }
}
