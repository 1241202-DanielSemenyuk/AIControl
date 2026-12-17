package eapli.aisafe.userprofilemanagement.application;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doThrow;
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

public class UserProfileRegistrationServiceTest {

    @Test
    public void ensureRegisterRejectsExistingProfileWithSameEmail() {
        // Arrange
        final TransactionalContext tx = mock(TransactionalContext.class);
        final EventPublisher dispatcher = mock(EventPublisher.class);
        final UserProfileRepository repository = mock(UserProfileRepository.class);
        final UserProfile existing = mock(UserProfile.class);
        final UserRegisteredEvent event = validEvent();

        when(repository.findByEmail(event.systemUser().email().toString())).thenReturn(Optional.of(existing));

        final UserProfileRegistrationService subject = new UserProfileRegistrationService(tx, dispatcher, repository);

        // Act
        try {
            subject.register(event);
        } catch (final IllegalStateException e) {
            // Assert
            assertEquals("User profile already exists for email: " + event.systemUser().email(), e.getMessage());
            return;
        } finally {
            verify(tx).beginTransaction();
            verify(tx).rollback();
            verify(tx, never()).commit();
            verify(tx).close();
            verify(repository, never()).save(any(UserProfile.class));
            verify(dispatcher).publish(any(UserProfileCreationFailedEvent.class));
        }

        throw new AssertionError("Expected IllegalStateException to be thrown");
    }

    @Test(expected = IllegalStateException.class)
    public void ensureRegisterRollsBackAndPublishesWhenSystemUserMissing() {
        // Arrange
        final TransactionalContext tx = mock(TransactionalContext.class);
        final EventPublisher dispatcher = mock(EventPublisher.class);
        final UserProfileRepository repository = mock(UserProfileRepository.class);
        final UserRegisteredEvent event = new UserRegisteredEvent(null, "+351912345678",
                Collections.singletonList(new SkillAssessmentDTO("IFR", LocalDate.now())),
                LocalDate.now().plusDays(1));

        final UserProfileRegistrationService subject = new UserProfileRegistrationService(tx, dispatcher, repository);

        try {
            // Act
            subject.register(event);
        } finally {
            // Assert
            verify(tx).beginTransaction();
            verify(tx).rollback();
            verify(tx, never()).commit();
            verify(tx).close();
            verify(dispatcher).publish(any(UserProfileCreationFailedEvent.class));
            verify(repository, never()).save(any(UserProfile.class));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureRegisterRollsBackAndPublishesWhenProfileDataIsInvalid() {
        // Arrange
        final TransactionalContext tx = mock(TransactionalContext.class);
        final EventPublisher dispatcher = mock(EventPublisher.class);
        final UserProfileRepository repository = mock(UserProfileRepository.class);
        final UserRegisteredEvent event = new UserRegisteredEvent(validSystemUser(), "+351912345678",
                Collections.singletonList(new SkillAssessmentDTO("IFR", LocalDate.now().minusDays(1))), null);

        when(repository.findByEmail(event.systemUser().email().toString())).thenReturn(Optional.empty());

        final UserProfileRegistrationService subject = new UserProfileRegistrationService(tx, dispatcher, repository);

        try {
            // Act
            subject.register(event);
        } finally {
            // Assert
            verify(tx).beginTransaction();
            verify(tx).rollback();
            verify(tx, never()).commit();
            verify(tx).close();
            verify(dispatcher).publish(any(UserProfileCreationFailedEvent.class));
            verify(repository, never()).save(any(UserProfile.class));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureRegisterRollsBackAndPublishesWhenSkillRenewalDateIsFuture() {
        // Arrange
        final TransactionalContext tx = mock(TransactionalContext.class);
        final EventPublisher dispatcher = mock(EventPublisher.class);
        final UserProfileRepository repository = mock(UserProfileRepository.class);
        final UserRegisteredEvent event = new UserRegisteredEvent(validSystemUser(), "+351912345678",
                Collections.singletonList(new SkillAssessmentDTO("IFR", LocalDate.now().plusDays(1))),
                LocalDate.now().plusDays(1));

        when(repository.findByEmail(event.systemUser().email().toString())).thenReturn(Optional.empty());

        final UserProfileRegistrationService subject = new UserProfileRegistrationService(tx, dispatcher, repository);

        try {
            // Act
            subject.register(event);
        } finally {
            // Assert
            verify(tx).beginTransaction();
            verify(tx).rollback();
            verify(tx, never()).commit();
            verify(tx).close();
            verify(dispatcher).publish(any(UserProfileCreationFailedEvent.class));
            verify(repository, never()).save(any(UserProfile.class));
        }
    }

    @Test(expected = IllegalStateException.class)
    public void ensureRegisterRollsBackAndPublishesWhenRepositorySaveFails() {
        // Arrange
        final TransactionalContext tx = mock(TransactionalContext.class);
        final EventPublisher dispatcher = mock(EventPublisher.class);
        final UserProfileRepository repository = mock(UserProfileRepository.class);
        final UserRegisteredEvent event = validEvent();

        when(repository.findByEmail(event.systemUser().email().toString())).thenReturn(Optional.empty());
        doThrow(new IllegalStateException("db failure")).when(repository).save(any(UserProfile.class));

        final UserProfileRegistrationService subject = new UserProfileRegistrationService(tx, dispatcher, repository);

        try {
            // Act
            subject.register(event);
        } finally {
            // Assert
            verify(tx).beginTransaction();
            verify(tx).rollback();
            verify(tx, never()).commit();
            verify(tx).close();
            verify(dispatcher).publish(any(UserProfileCreationFailedEvent.class));
        }
    }

    private static UserRegisteredEvent validEvent() {
        return new UserRegisteredEvent(validSystemUser(), "+351912345678",
                Collections.singletonList(new SkillAssessmentDTO("IFR", LocalDate.now().minusDays(1))),
                LocalDate.now().plusDays(1));
    }

    private static SystemUser validSystemUser() {
        return UserBuilderHelper.builder()
                .withUsername("profile.user")
                .withPassword("Password1")
                .withName("Profile", "User")
                .withEmail("profile.user@email.local")
                .withRoles(Set.of(Role.valueOf("ADMIN")))
                .build();
    }
}
