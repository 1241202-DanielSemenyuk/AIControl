package eapli.aisafe.airportmanagement.domain;

import org.junit.Test;
import static org.junit.Assert.*;

public class AirportNameTest {

    // --- Null and Empty validation tests ---

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeNull() {
        // Arrange
        String invalidName = null;

        // Act
        new AirportName(invalidName);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeEmpty() {
        // Arrange
        String invalidName = "";

        // Act
        new AirportName(invalidName);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeBlankSpaces() {
        // Arrange
        String invalidName = "    ";

        // Act
        new AirportName(invalidName);
    }

    // --- Happy Path ---

    @Test
    public void ensureValidAirportNameIsInstantiated() {
        // Arrange
        String validName = "Francisco Sa Carneiro";

        // Act
        AirportName subject = new AirportName(validName);

        // Assert
        assertNotNull("The object should be successfully instantiated", subject);
        assertEquals("The stored name should match the input", validName, subject.toString());
    }
}
