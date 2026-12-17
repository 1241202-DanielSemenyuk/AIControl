package eapli.aisafe.airportmanagement.domain;

import org.junit.Test;
import static org.junit.Assert.*;

public class IATAAirportCodeTest {

    // --- null/empty tests ---

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeNull() {
        // Arrange
        String invalidIATA = null;

        // Act
        new IATAAirportCode(invalidIATA);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeEmpty() {
        // Arrange
        String invalidIATA = "";

        // Act
        new IATAAirportCode(invalidIATA);
    }


    // --- Size tests ---

    @Test(expected = IllegalArgumentException.class)
    public void ensureIATAIdentifierCannotHaveTwoOrLessLetters() {
        // Arrange
        String invalidIATA = "PT";
        // Act
        new IATAAirportCode(invalidIATA);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureIATAIdentifierCannotHaveFourOrMoreLetters() {
        // Arrange
        String invalidIATA = "PTLP";
        // Act
        new IATAAirportCode(invalidIATA);
    }


    // --- Code Content Tests ---

    @Test(expected = IllegalArgumentException.class)
    public void ensureIATACodeCannotContainNumbers() {
        // Arrange
        String invalidIATA = "P1T";

        // Act
        new IATAAirportCode(invalidIATA);

        // Assert is handled by the expected exception
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureIATACodeCannotContainSpecialCharacters() {
        // Arrange
        String invalidIATA = "PT-";

        // Act
        new IATAAirportCode(invalidIATA);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureIATACodeCannotContainSpaces() {
        // Arrange
        String invalidIATA = "P T";

        // Act
        new IATAAirportCode(invalidIATA);
    }

    // --- Success Case (Happy Path) ---

    @Test
    public void ensureValidIATACodeIsInstantiated() {
        // Arrange
        String validIATA = "OPO";

        // Act
        IATAAirportCode subject = new IATAAirportCode(validIATA);

        // Assert
        assertNotNull("The object should be successfully instantiated", subject);
        assertEquals("The stored code should match the input", validIATA, subject.toString());
    }

}
