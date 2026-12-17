package eapli.aisafe.registeraircraftmodel.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ACMPhysicsTest {

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotHaveNegativeValues() {
        // Arrange & Act
        new ACMPhysics(-1, 10, 10, 10, 10);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotHaveNonFiniteValues() {
        // Arrange & Act
        new ACMPhysics(Double.NaN, 10, 10, 10, 10);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotHaveNegativePassengerCapacity() {
        // Arrange & Act
        new ACMPhysics(41000, 79000, 62000, 23800, -1);
    }

    @Test
    public void ensureValidPhysicsAreInstantiated() {
        // Arrange
        final double emptyWeight = 41000;
        final double maxTakeOffWeight = 79000;
        final double maxZeroFuelWeight = 62000;
        final double maxFuelCapacity = 23800;
        final int maxPassengerCapacity = 200;

        // Act
        final ACMPhysics subject = new ACMPhysics(emptyWeight, maxTakeOffWeight, maxZeroFuelWeight, maxFuelCapacity,
                maxPassengerCapacity);

        // Assert
        assertEquals(emptyWeight, subject.getEmptyWeight(), 0.0);
        assertEquals(maxTakeOffWeight, subject.getMaxTakeOffWeight(), 0.0);
        assertEquals(maxZeroFuelWeight, subject.getMaxZeroFuelWeight(), 0.0);
        assertEquals(maxFuelCapacity, subject.getMaxFuelCapacity(), 0.0);
        assertEquals(maxPassengerCapacity, subject.maxPassengerCapacity());
    }
}

