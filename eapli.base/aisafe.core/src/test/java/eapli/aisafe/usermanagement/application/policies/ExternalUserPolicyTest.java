package eapli.aisafe.usermanagement.application.policies;

import java.time.LocalDate;
import java.util.Collections;

import org.junit.Test;

import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;
import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;

/**
 * Unit tests for {@link ExternalUserPolicy}.
 * Verifies AC031.5: external users are only validated for syntax/uniqueness by
 * the framework; the policy itself adds no domain restriction.
 */
public class ExternalUserPolicyTest {

    // -----------------------------------------------------------------------
    // DTO stub
    // -----------------------------------------------------------------------

    private UserRegistryDTO dto(String email) {
        return new UserRegistryDTO("extuser", "P@ssw0rd1", "E", "X", email, "PILOT",
                "+351912345678", Collections.<SkillAssessmentDTO>emptyList(), LocalDate.now().plusMonths(1));
    }

    // -----------------------------------------------------------------------
    // All valid email patterns are accepted without restriction
    // -----------------------------------------------------------------------

    @Test
    public void ensureExternalGmailEmailIsAccepted() {
        // Arrange
        final ExternalUserPolicy subject = new ExternalUserPolicy();
        // Act (no exception expected)
        subject.ensure(dto("sample@example.org"));
    }

    @Test
    public void ensureExternalOtherDomainEmailIsAccepted() {
        // Arrange
        final ExternalUserPolicy subject = new ExternalUserPolicy();
        // Act
        subject.ensure(dto("sample@example.org"));
    }

    @Test
    public void ensureAISafeDomainIsAlsoAcceptedForExternalPolicy() {
        // Arrange – the policy itself never restricts; framework handles uniqueness
        final ExternalUserPolicy subject = new ExternalUserPolicy();
        // Act
        subject.ensure(dto("collaborator@aisafe.local"));
    }

    @Test
    public void ensureNullEmailIsToleratedByExternalPolicy() {
        // Arrange – ExternalUserPolicy is a no-op; it does not validate email syntax
        final ExternalUserPolicy subject = new ExternalUserPolicy();
        // Act – must not throw (syntax validation is the framework's responsibility)
        subject.ensure(dto(null));
    }

    @Test
    public void ensureEmptyEmailIsToleratedByExternalPolicy() {
        // Arrange
        final ExternalUserPolicy subject = new ExternalUserPolicy();
        // Act
        subject.ensure(dto(""));
    }
}
