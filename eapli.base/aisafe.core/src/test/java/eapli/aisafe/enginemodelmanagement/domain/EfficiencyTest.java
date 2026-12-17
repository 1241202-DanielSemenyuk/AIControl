package eapli.aisafe.enginemodelmanagement.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class EfficiencyTest {

    @Test
    public void ensureEfficiencyCanBeCreated() {
        // Arrange & Act
        final Efficiency subject = new Efficiency(0.8);

        // Assert
        assertEquals("0.8", subject.toString());
    }

    @Test
    public void ensureEfficiencyEqualityUsesNumericValue() {
        // Arrange
        final Efficiency first = new Efficiency(0.8);
        final Efficiency second = new Efficiency(0.8);

        // Act & Assert
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void ensureDifferentEfficiencyValuesAreNotEqual() {
        // Arrange
        final Efficiency first = new Efficiency(0.8);
        final Efficiency second = new Efficiency(0.9);

        // Act & Assert
        assertNotEquals(first, second);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureEfficiencyRejectsZero() {
        // Arrange & Act
        new Efficiency(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureEfficiencyRejectsNegative() {
        // Arrange & Act
        new Efficiency(-1);
    }
}
