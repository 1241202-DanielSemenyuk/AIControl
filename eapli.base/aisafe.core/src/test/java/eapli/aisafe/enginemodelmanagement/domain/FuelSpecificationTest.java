package eapli.aisafe.enginemodelmanagement.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class FuelSpecificationTest {

    @Test
    public void ensureFuelSpecificationCanBeCreated() {
        // Arrange & Act
        final FuelSpecification subject = new FuelSpecification(" JET A-1 ", 0.804, 43.15);

        // Assert
        assertEquals("JET A-1", subject.name());
        assertEquals(0.804, subject.density(), 0.0001);
        assertEquals(43.15, subject.specificEnergy(), 0.0001);
        assertEquals("JET A-1", subject.toString());
    }

    @Test
    public void ensureFuelSpecificationEqualityIsCaseInsensitiveOnName() {
        // Arrange
        final FuelSpecification first = new FuelSpecification("JET A-1", 0.804, 43.15);
        final FuelSpecification second = new FuelSpecification(" jet a-1 ", 0.804, 43.15);

        // Act & Assert
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void ensureFuelSpecificationEqualityUsesAllValues() {
        // Arrange
        final FuelSpecification first = new FuelSpecification("JET A-1", 0.804, 43.15);
        final FuelSpecification second = new FuelSpecification(" jet a-1 ", 0.804, 43.15);

        // Act & Assert
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void ensureDifferentFuelSpecificationValuesAreNotEqual() {
        // Arrange
        final FuelSpecification first = new FuelSpecification("JET A-1", 0.804, 43.15);
        final FuelSpecification second = new FuelSpecification("JET A-1", 0.800, 43.15);

        // Act & Assert
        assertNotEquals(first, second);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureFuelRejectsNullName() {
        // Arrange & Act
        new FuelSpecification(null, 0.804, 43.15);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureFuelRejectsBlankName() {
        // Arrange & Act
        new FuelSpecification(" ", 0.804, 43.15);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureFuelRejectsNonPositiveDensity() {
        // Arrange & Act
        new FuelSpecification("JET A-1", 0, 43.15);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureFuelRejectsNonPositiveSpecificEnergy() {
        // Arrange & Act
        new FuelSpecification("JET A-1", 0.804, -1);
    }
}
