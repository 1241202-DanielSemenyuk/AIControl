package eapli.aisafe.userprofilemanagement.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import eapli.aisafe.userprofilemanagement.domain.valueobjects.SecurityClearanceDate;
import eapli.aisafe.userprofilemanagement.domain.valueobjects.UserPhone;
import org.junit.Test;

import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;
import eapli.aisafe.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

public class UserProfileTest {

    @Test
    public void ensureProfileCanBeCreatedFromFactory() {
        // Arrange
        final SystemUser systemUser = UserBuilderHelper.builder()
                .withUsername("profileuser")
                .withPassword("Password1")
                .withName("Profile", "User")
                .withEmail("profile.user@email.local")
                .withRoles(Set.of(Role.valueOf("ADMIN")))
                .build();

        final UserProfileFactory factory = new UserProfileFactory();

        // Act
        final UserProfile subject = factory.create(
                systemUser,
                "+351912345678",
                List.of(new SkillAssessmentDTO("IFR recertified", LocalDate.now().minusMonths(3))),
                LocalDate.now().plusMonths(6));

        // Assert
        assertNotNull(subject);
        assertEquals(systemUser.email().toString(), subject.identity());
        assertEquals("+351912345678", subject.phone().value());
        assertEquals(1, subject.skillAssessments().size());
        assertEquals("IFR recertified", subject.skillAssessments().get(0).skill());
        assertEquals("ADMIN", subject.role());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureInternalProfileRequiresSecurityFieldsInsideAggregate() {
        // Arrange
        final SystemUser systemUser = UserBuilderHelper.builder()
                .withUsername("profileuser2")
                .withPassword("Password1")
                .withName("Profile", "User")
                .withEmail("profile.user2@email.local")
                .withRoles(Set.of(Role.valueOf("ADMIN")))
                .build();

        final UserProfileFactory factory = new UserProfileFactory();

        // Act
        factory.create(systemUser, "+351912345679", List.of(), null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureProfileRequiresSystemUser() {
        // Arrange
        final UserProfileFactory factory = new UserProfileFactory();

        // Act
        factory.create(null, "+351912345678", List.of(), LocalDate.now().plusMonths(1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureProfileRequiresPhone() {
        // Arrange
        final SystemUser systemUser = UserBuilderHelper.builder()
                .withUsername("profileuser3")
                .withPassword("Password1")
                .withName("Profile", "User")
                .withEmail("profile.user3@email.local")
                .withRoles(Set.of(Role.valueOf("ADMIN")))
                .build();
        final UserProfileFactory factory = new UserProfileFactory();

        // Act
        factory.create(systemUser, null, List.of(), LocalDate.now().plusMonths(1));
    }

    @Test(expected = IllegalStateException.class)
    public void ensureProfileRequiresSkillsListNotEmpty() {
        // Arrange
        final SystemUser systemUser = UserBuilderHelper.builder()
                .withUsername("profileuser4")
                .withPassword("Password1")
                .withName("Profile", "User")
                .withEmail("profile.user4@email.local")
                .withRoles(Set.of(Role.valueOf("ADMIN")))
                .build();
        final UserPhone phone = new UserPhone("+351912345678");
        final SecurityClearanceDate clearance = new SecurityClearanceDate(LocalDate.now().plusMonths(1));

        // Act
        UserProfile.create(systemUser, phone, List.of(), clearance);
    }

    @Test
    public void ensureSameAsWorksByEmail() {
        // Arrange
        final SystemUser systemUser = UserBuilderHelper.builder()
                .withUsername("user5")
                .withPassword("Password1")
                .withName("A", "B")
                .withEmail("user5@email.local")
                .withRoles(Set.of(Role.valueOf("ADMIN")))
                .build();
        final UserProfileFactory factory = new UserProfileFactory();
        final UserProfile p1 = factory.create(systemUser, "+351912345678",
                List.of(new SkillAssessmentDTO("S1", LocalDate.now().minusDays(1))),
                LocalDate.now().plusMonths(1));

        // Act & Assert
        assertTrue(p1.sameAs(p1));
        assertFalse(p1.sameAs(null));
        assertFalse(p1.sameAs("other"));
    }

    @Test
    public void ensureEqualsAndHashCodeWork() {
        // Arrange
        final SystemUser systemUser = UserBuilderHelper.builder()
                .withUsername("user6")
                .withPassword("Password1")
                .withName("A", "B")
                .withEmail("user6@email.local")
                .withRoles(Set.of(Role.valueOf("ADMIN")))
                .build();
        final UserProfileFactory factory = new UserProfileFactory();
        final UserProfile p1 = factory.create(systemUser, "+351912345678",
                List.of(new SkillAssessmentDTO("S1", LocalDate.now().minusDays(1))),
                LocalDate.now().plusMonths(1));

        // Act & Assert
        assertEquals(p1, p1);
        assertEquals(p1.hashCode(), p1.hashCode());
    }

    @Test
    public void ensureNameAndIdentityDelegation() {
        // Arrange
        final SystemUser systemUser = UserBuilderHelper.builder()
                .withUsername("user7")
                .withPassword("Password1")
                .withName("John", "Doe")
                .withEmail("john.doe@email.local")
                .withRoles(Set.of(Role.valueOf("ADMIN")))
                .build();
        final UserProfileFactory factory = new UserProfileFactory();
        final UserProfile subject = factory.create(systemUser, "+351912345678",
                List.of(new SkillAssessmentDTO("S1", LocalDate.now().minusDays(1))),
                LocalDate.now().plusMonths(1));

        // Act & Assert
        assertEquals("john.doe@email.local", subject.identity());
        assertEquals("John Doe", subject.name().toString());
    }
}
