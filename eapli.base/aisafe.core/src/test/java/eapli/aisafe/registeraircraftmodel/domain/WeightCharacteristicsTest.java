package eapli.aisafe.registeraircraftmodel.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class WeightCharacteristicsTest {

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeCreatedWithNonPositiveAerodynamicValues() {
        // Arrange & Act
        new WeightCharacteristics(0, 1.2, 120, 9.5, 12000, 820, "TurboFan");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeCreatedWithBlankMotorizationType() {
        // Arrange & Act
        new WeightCharacteristics(0.03, 1.2, 120, 9.5, 12000, 820, " ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeCreatedWithNonFiniteValues() {
        // Arrange & Act
        new WeightCharacteristics(Double.POSITIVE_INFINITY, 1.2, 120, 9.5, 12000, 820, "TurboFan");
    }

    @Test
    public void ensureValidWeightCharacteristicsAreInstantiated() {
        // Arrange
        final WeightCharacteristics subject = new WeightCharacteristics(0.03, 1.2, 120, 9.5, 12000, 820, "TurboFan");

        // Assert
        assertEquals(0.03, subject.getDragCoefficient(), 0.0);
        assertEquals(1.2, subject.getLiftCoefficient(), 0.0);
        assertEquals(120, subject.getWingArea(), 0.0);
        assertEquals(9.5, subject.getAspectRatio(), 0.0);
        assertEquals(12000, subject.getServiceCeiling(), 0.0);
        assertEquals(820, subject.getCruiseSpeed(), 0.0);
        assertEquals("TurboFan", subject.getMotorizationType());
    }
}

