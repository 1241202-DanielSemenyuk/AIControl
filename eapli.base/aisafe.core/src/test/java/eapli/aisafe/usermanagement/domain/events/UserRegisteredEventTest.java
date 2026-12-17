package eapli.aisafe.usermanagement.domain.events;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.junit.Test;

import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;
import eapli.aisafe.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

/**
 * Unit tests for {@link UserRegisteredEvent}.
 * Verifies that every field is correctly stored and that edge-case inputs
 * (null skills list) are handled defensively.
 */
public class UserRegisteredEventTest {

    // -----------------------------------------------------------------------
    // Helper
    // -----------------------------------------------------------------------

    private SystemUser buildUser(String username, String email) {
        return UserBuilderHelper.builder()
                .withUsername(username)
                .withPassword("P@ssw0rd1")
                .withName("First", "Last")
                .withEmail(email)
                .withRoles(Set.of(Role.valueOf("ADMIN")))
                .build();
    }

    // -----------------------------------------------------------------------
    // Happy path – all fields stored
    // -----------------------------------------------------------------------

    @Test
    public void ensureEventStoresSystemUser() {
        // Arrange
        final SystemUser user = buildUser("user1", "user1@email.local");

        // Act
        final UserRegisteredEvent subject = new UserRegisteredEvent(
                user, "+351912345678", Collections.emptyList(), LocalDate.now().plusMonths(6));

        // Assert
        assertNotNull(subject);
        assertEquals(user, subject.systemUser());
    }

    @Test
    public void ensureEventStoresPhone() {
        // Arrange
        final String phone = "+351912345678";

        // Act
        final UserRegisteredEvent subject = new UserRegisteredEvent(
                buildUser("u2", "u2@email.local"),
                phone, Collections.emptyList(), LocalDate.now().plusMonths(1));

        // Assert
        assertEquals(phone, subject.phone());
    }

    @Test
    public void ensureEventStoresSkillAssessments() {
        // Arrange
        final List<SkillAssessmentDTO> skills =
                List.of(new SkillAssessmentDTO("IFR", LocalDate.now().minusDays(1)));

        // Act
        final UserRegisteredEvent subject = new UserRegisteredEvent(
                buildUser("u3", "u3@email.local"),
                "+351912345678", skills, LocalDate.now().plusMonths(1));

        // Assert
        assertEquals(1, subject.skillAssessments().size());
        assertEquals("IFR", subject.skillAssessments().get(0).skill());
    }

    @Test
    public void ensureEventStoresSecurityClearanceDate() {
        // Arrange
        final LocalDate clearance = LocalDate.now().plusYears(2);

        // Act
        final UserRegisteredEvent subject = new UserRegisteredEvent(
                buildUser("u4", "u4@email.local"),
                "+351912345678", Collections.emptyList(), clearance);

        // Assert
        assertEquals(clearance, subject.securityClearanceDate());
    }

    // -----------------------------------------------------------------------
    // Defensive – null skills list becomes empty list
    // -----------------------------------------------------------------------

    @Test
    public void ensureNullSkillsListIsConvertedToEmptyList() {
        // Act
        final UserRegisteredEvent subject = new UserRegisteredEvent(
                buildUser("u5", "u5@email.local"),
                "+351912345678", null, LocalDate.now().plusMonths(1));

        // Assert
        assertNotNull(subject.skillAssessments());
        assertTrue(subject.skillAssessments().isEmpty());
    }

    // -----------------------------------------------------------------------
    // Defensive – null systemUser is stored but not validated here
    // (validation is the responsibility of UserProfileRegistration)
    // -----------------------------------------------------------------------

    @Test
    public void ensureNullSystemUserIsStoredWithoutError() {
        // Act
        final UserRegisteredEvent subject = new UserRegisteredEvent(
                null, "+351912345678", Collections.emptyList(), LocalDate.now().plusMonths(1));

        // Assert
        assertEquals(null, subject.systemUser());
    }
}
