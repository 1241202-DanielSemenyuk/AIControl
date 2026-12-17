package eapli.aisafe.userprofilemanagement.domain.valueobjects;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.time.LocalDate;
import org.junit.Test;

public class SkillAssessmentTest {

    @Test(expected = IllegalArgumentException.class)
    public void ensureSkillCannotBeNull() {
        // Act & Assert
        new SkillAssessment(null, LocalDate.now().minusMonths(1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureLastRenewalDateCannotBeNull() {
        // Act & Assert
        new SkillAssessment("IFR", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureLastRenewalDateMustBeInThePast() {
        // Act & Assert
        new SkillAssessment("IFR", LocalDate.now().plusDays(1));
    }

    @Test
    public void ensureSkillAssessmentStoresAllFields() {
        // Arrange
        final LocalDate lastRenewalDate = LocalDate.now().minusMonths(3);

        // Act
        final SkillAssessment subject = new SkillAssessment("IFR", lastRenewalDate);

        // Assert
        assertNotNull(subject);
        assertEquals("IFR", subject.skill());
        assertEquals(lastRenewalDate.plusYears(5), subject.nextRenewalDate());
        assertEquals(lastRenewalDate, subject.lastRenewalDate());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureSkillCannotBeEmpty() {
        // Act & Assert
        new SkillAssessment("", LocalDate.now().minusMonths(1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureLastRenewalDateCannotBeToday() {
        // Act & Assert
        new SkillAssessment("IFR", LocalDate.now());
    }

    @Test
    public void ensureSkillIsTrimmed() {
        // Arrange
        final String untrimmed = "  IFR  ";
        final LocalDate lastRenewalDate = LocalDate.now().minusMonths(3);

        // Act
        final SkillAssessment subject = new SkillAssessment(untrimmed, lastRenewalDate);

        // Assert
        assertEquals("IFR", subject.skill());
    }
}
