package eapli.aisafe.manufacturermanagement.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class ManufacturerNameTest {

    @Test
    public void ensureManufacturerNameIsTrimmedButCaseIsPreserved() {
        // Arrange & Act
        final ManufacturerName subject = new ManufacturerName(" Rolls-Royce ");

        // Assert
        assertEquals("Rolls-Royce", subject.toString());
    }

    @Test
    public void ensureManufacturerNameEqualityIsCaseInsensitive() {
        // Arrange
        final ManufacturerName first = new ManufacturerName("Rolls-Royce");
        final ManufacturerName second = new ManufacturerName(" rolls-royce ");

        // Act & Assert
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void ensureDifferentManufacturerNamesAreNotEqual() {
        // Arrange
        final ManufacturerName first = new ManufacturerName("Rolls-Royce");
        final ManufacturerName second = new ManufacturerName("GE Aerospace");

        // Act & Assert
        assertNotEquals(first, second);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureManufacturerNameRejectsNull() {
        // Arrange & Act
        new ManufacturerName(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureManufacturerNameRejectsBlank() {
        // Arrange & Act
        new ManufacturerName("   ");
    }
}
