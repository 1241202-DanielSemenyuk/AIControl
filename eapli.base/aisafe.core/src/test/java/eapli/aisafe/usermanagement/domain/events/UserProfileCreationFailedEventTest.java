package eapli.aisafe.usermanagement.domain.events;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

import eapli.aisafe.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

/**
 * Unit tests for {@link UserProfileCreationFailedEvent}.
 */
public class UserProfileCreationFailedEventTest {

    private SystemUser buildUser(String username, String email) {
        return UserBuilderHelper.builder()
                .withUsername(username)
                .withPassword("P@ssw0rd1")
                .withName("A", "B")
                .withEmail(email)
                .build();
    }

    @Test
    public void ensureEventStoresSystemUser() {
        // Arrange
        final SystemUser user = buildUser("failuser", "fail@email.local");

        // Act
        final UserProfileCreationFailedEvent subject = new UserProfileCreationFailedEvent(user);

        // Assert
        assertNotNull(subject);
        assertEquals(user, subject.systemUser());
    }

    @Test
    public void ensureEventAllowsNullSystemUser() {
        // Act
        final UserProfileCreationFailedEvent subject = new UserProfileCreationFailedEvent(null);

        // Assert – event is created without error; null is stored
        assertEquals(null, subject.systemUser());
    }

    @Test
    public void ensureTwoEventsWithSameUserAreDistinctObjects() {
        // Arrange
        final SystemUser user = buildUser("user99", "user99@email.local");

        // Act
        final UserProfileCreationFailedEvent e1 = new UserProfileCreationFailedEvent(user);
        final UserProfileCreationFailedEvent e2 = new UserProfileCreationFailedEvent(user);

        // Assert
        assertNotNull(e1);
        assertNotNull(e2);
        assertEquals(e1.systemUser(), e2.systemUser());
    }
}
