package eapli.aisafe.usermanagement.application;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Set;

import org.junit.Test;

import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;
import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import eapli.aisafe.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.pubsub.EventPublisher;

public class UserRegistrationServiceTest {

    @Test
    public void ensureRegisterUserPublishesUserRegisteredEvent() {
        // Arrange
        final SystemUserRegistrationService registrationService = mock(SystemUserRegistrationService.class);
        final EventPublisher publisher = mock(EventPublisher.class);
        final SystemUser created = buildUser("publisher.user", "publisher.user@email.local");
        final UserRegistryDTO dto = dto("publisher.user", "ADMIN", "publisher.user@email.local");

        when(registrationService.registerUser(dto)).thenReturn(created);

        final UserRegistrationService subject = new UserRegistrationService(registrationService, publisher);

        // Act
        final SystemUser result = subject.registerUser(dto);

        // Assert
        assertSame(created, result);
        verify(publisher).publish(any());
    }

    @Test(expected = IllegalStateException.class)
    public void ensureRegisterUserPropagatesRegistrationFailure() {
        // Arrange
        final SystemUserRegistrationService registrationService = mock(SystemUserRegistrationService.class);
        final EventPublisher publisher = mock(EventPublisher.class);
        final UserRegistryDTO dto = dto("failing.user", "ADMIN", "failing.user@email.local");

        when(registrationService.registerUser(dto)).thenThrow(new IllegalStateException("boom"));

        final UserRegistrationService subject = new UserRegistrationService(registrationService, publisher);

        // Act
        subject.registerUser(dto);

        // Assert
        verify(publisher, never()).publish(any());
    }

    @Test(expected = NullPointerException.class)
    public void ensureConstructorRejectsNullRegistrationService() {
        // Arrange + Act
        new UserRegistrationService(null, mock(EventPublisher.class));
    }

    @Test(expected = NullPointerException.class)
    public void ensureConstructorRejectsNullEventPublisher() {
        // Arrange + Act
        new UserRegistrationService(mock(SystemUserRegistrationService.class), null);
    }

    private static UserRegistryDTO dto(final String username, final String role, final String email) {
        return new UserRegistryDTO(
                username,
                "Password1",
                "First",
                "Last",
                email,
                role,
                "+351912345678",
                Collections.singletonList(new SkillAssessmentDTO("IFR", LocalDate.now().minusDays(1))),
                LocalDate.now().plusMonths(3));
    }

    private static SystemUser buildUser(final String username, final String email) {
        return UserBuilderHelper.builder()
                .withUsername(username)
                .withPassword("Password1")
                .withName("First", "Last")
                .withEmail(email)
                .withRoles(Set.of(Role.valueOf("ADMIN")))
                .build();
    }
}
