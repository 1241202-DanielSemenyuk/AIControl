package eapli.aisafe.airportmanagement.domain;

import org.junit.Test;
import static org.junit.Assert.*;

public class ICAOAirportCodeTest {

    // --- null/empty tests ---

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeNull() {
        // Arrange
        String invalidICAO = null;

        // Act
        new ICAOAirportCode(invalidICAO);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeEmpty() {
        // Arrange
        String invalidICAO = "";

        // Act
        new ICAOAirportCode(invalidICAO);
    }

    // --- Size tests ---

    @Test(expected = IllegalArgumentException.class)
    public void ensureICAOIdentifierCannotHaveThreeOrLessLetters() {
        // Arrange
        String invalidICAO = "LPP"; // Apenas 3 letras

        // Act
        new ICAOAirportCode(invalidICAO);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureICAOIdentifierCannotHaveFiveOrMoreLetters() {
        // Arrange
        String invalidICAO = "LPPTA"; // 5 letras

        // Act
        new ICAOAirportCode(invalidICAO);
    }

    // --- Code Content Tests ---

    @Test(expected = IllegalArgumentException.class)
    public void ensureICAOCodeCannotContainNumbers() {
        // Arrange
        String invalidICAO = "LPP1";

        // Act
        new ICAOAirportCode(invalidICAO);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureICAOCodeCannotContainSpecialCharacters() {
        // Arrange
        String invalidICAO = "LPP-";

        // Act
        new ICAOAirportCode(invalidICAO);
    }

    // --- Success Case (Happy Path) ---

    @Test
    public void ensureValidICAOCodeIsInstantiated() {
        // Arrange
        String validICAO = "LPPT";

        // Act
        ICAOAirportCode subject = new ICAOAirportCode(validICAO);

        // Assert
        assertNotNull("The object should be successfully instantiated", subject);
        assertEquals("The stored code should match the input", validICAO, subject.toString());
    }
}
