package eapli.aisafe.airportmanagement.domain;


import org.junit.Test;
import static org.junit.Assert.*;

public class TownTest {

    // --- Null and Empty validation tests ---

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeNull() {
        // Arrange
        String invalidName = null;

        // Act
        new Town(invalidName, 1L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeEmpty() {
        // Arrange
        String invalidName = "";

        // Act
        new Town(invalidName, 1L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeBlankSpaces() {
        // Arrange
        String invalidName = "    ";

        // Act
        new Town(invalidName, 1L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotHaveNullCountryId() {
        // Arrange
        String validName = "Maia";

        // Act
        new Town(validName, null);
    }

    // --- Happy Path ---

    @Test
    public void ensureValidTownIsInstantiated() {
        // Arrange
        String validName = "Maia";
        Long validCountryId = 1L;

        // Act
        Town subject = new Town(validName, validCountryId);

        // Assert
        assertNotNull("The object should be successfully instantiated", subject);
        assertEquals("The stored name should match the input", validName, subject.toString());
        assertEquals("The stored country should match the input", validCountryId, subject.countryId());
    }
}
