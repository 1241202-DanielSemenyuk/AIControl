package eapli.aisafe.countrymanagement.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class CountryNameTest {

    @Test
    public void ensureCountryNameIsTrimmedButCaseIsPreserved() {
        // Arrange & Act
        final CountryName subject = new CountryName(" Portugal ");

        // Assert
        assertEquals("Portugal", subject.toString());
    }

    @Test
    public void ensureCountryNameEqualityIsCaseInsensitive() {
        // Arrange
        final CountryName first = new CountryName("Portugal");
        final CountryName second = new CountryName(" portugal ");

        // Act & Assert
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void ensureDifferentCountryNamesAreNotEqual() {
        // Arrange
        final CountryName first = new CountryName("Portugal");
        final CountryName second = new CountryName("Spain");

        // Act & Assert
        assertNotEquals(first, second);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCountryNameRejectsNull() {
        // Arrange & Act
        new CountryName(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCountryNameRejectsBlank() {
        // Arrange & Act
        new CountryName("   ");
    }
}
