package eapli.aisafe.enginemodelmanagement.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class PowerTest {

    @Test
    public void ensurePowerCanBeCreated() {
        // Arrange & Act
        final Power subject = new Power(10.5);

        // Assert
        assertEquals("10.5", subject.toString());
    }

    @Test
    public void ensurePowerEqualityUsesNumericValue() {
        // Arrange
        final Power first = new Power(10.5);
        final Power second = new Power(10.5);

        // Act & Assert
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void ensureDifferentPowerValuesAreNotEqual() {
        // Arrange
        final Power first = new Power(10.5);
        final Power second = new Power(11.0);

        // Act & Assert
        assertNotEquals(first, second);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensurePowerRejectsNullEquivalentValue() {
        // Arrange & Act
        new Power(-0.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensurePowerRejectsZero() {
        // Arrange & Act
        new Power(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensurePowerRejectsNegative() {
        // Arrange & Act
        new Power(-1);
    }
}
