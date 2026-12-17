package eapli.aisafe.countrymanagement.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class CountryTest {

    @Test
    public void ensureCountryCanBeCreated() {
        // Arrange & Act
        final Country subject = Country.create("PT", "Portugal");

        // Assert
        assertNotNull(subject);
        assertEquals("Portugal", subject.name().toString());
        assertEquals("PT", subject.ituCode().code());
        assertNull(subject.identity());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCountryRejectsInvalidItuCode() {
        // Arrange & Act
        Country.create("", "Portugal");
    }

    @Test
    public void ensureCountrySameAsSelf() {
        // Arrange
        final Country subject = Country.create("PT", "Portugal");

        // Act & Assert
        assertTrue(subject.sameAs(subject));
    }

    @Test
    public void ensureTransientCountriesAreNotSameAsDifferentObject() {
        // Arrange
        final Country first = Country.create("PT", "Portugal");
        final Country second = Country.create("ES", "Spain");

        // Act & Assert
        assertFalse(first.sameAs(second));
    }

    @Test
    public void ensureCountriesWithSameBusinessIdAreSameAs() {
        // Arrange
        final Country first = Country.create("PT", "Portugal");
        final Country second = Country.create("PT", "Portugal");

        // Act & Assert
        assertTrue(first.sameAs(second));
    }
}
