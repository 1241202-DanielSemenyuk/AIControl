package eapli.aisafe.userprofilemanagement.domain.valueobjects;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

public class UserPhoneTest {

    @Test(expected = IllegalArgumentException.class)
    public void ensurePhoneCannotBeEmpty() {
        // Act
        new UserPhone("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensurePhoneCannotBeTooShort() {
        // Arrange
        final String tooShort = "123456";

        // Act
        new UserPhone(tooShort);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensurePhoneCannotBeTooLong() {
        // Arrange
        final String tooLong = "1234567890123456";

        // Act
        new UserPhone(tooLong);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensurePhoneCannotHaveLetters() {
        // Arrange
        final String invalid = "+35191234567a";

        // Act
        new UserPhone(invalid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensurePhoneCannotBeJustPlus() {
        // Act
        new UserPhone("+");
    }

    @Test
    public void ensureValidPhoneWithPlusCanBeCreated() {
        // Arrange
        final String valid = "+351912345678";

        // Act
        final UserPhone subject = new UserPhone(valid);

        // Assert
        assertNotNull(subject);
        assertEquals(valid, subject.value());
    }

    @Test
    public void ensureValidPhoneWithoutPlusCanBeCreated() {
        // Arrange
        final String valid = "912345678";

        // Act
        final UserPhone subject = new UserPhone(valid);

        // Assert
        assertNotNull(subject);
        assertEquals(valid, subject.value());
    }

    @Test
    public void ensurePhoneIsTrimmed() {
        // Arrange
        final String valid = "  +351912345678  ";

        // Act
        final UserPhone subject = new UserPhone(valid);

        // Assert
        assertEquals("+351912345678", subject.value());
    }



}
