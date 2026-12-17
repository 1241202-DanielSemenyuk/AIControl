package eapli.aisafe.userprofilemanagement.domain.valueobjects;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.time.LocalDate;

import org.junit.Test;

public class SecurityClearanceDateTest {

    @Test(expected = IllegalArgumentException.class)
    public void ensureClearanceCannotBeNull() {
        // Act
        new SecurityClearanceDate(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureClearanceCannotBeInPast() {
        // Arrange
        final LocalDate yesterday = LocalDate.now().minusDays(1);

        // Act
        new SecurityClearanceDate(yesterday);
    }

    @Test
    public void ensureTodayIsAccepted() {
        // Arrange
        final LocalDate today = LocalDate.now();

        // Act
        final SecurityClearanceDate subject = new SecurityClearanceDate(today);

        // Assert
        assertNotNull(subject);
        assertEquals(today, subject.value());
    }

    @Test
    public void ensureFutureDateIsAccepted() {
        // Arrange
        final LocalDate nextMonth = LocalDate.now().plusMonths(1);

        // Act
        final SecurityClearanceDate subject = new SecurityClearanceDate(nextMonth);

        // Assert
        assertNotNull(subject);
        assertEquals(nextMonth, subject.value());
    }
}
