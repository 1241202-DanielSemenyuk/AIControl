package eapli.aisafe.enginemodelmanagement.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class AvailableFuelsTest {

    @Test
    public void ensureHardcodedFuelsAreAvailable() {
        // Arrange & Act
        final FuelSpecification subject = AvailableFuels.requireByName("JET A-1");

        // Assert
        assertEquals("JET A-1", subject.name());
        assertEquals(0.804, subject.density(), 0.0001);
        assertEquals(43.15, subject.specificEnergy(), 0.0001);
    }

    @Test
    public void ensureFindByNameReturnsEmptyForUnknownFuel() {
        // Arrange & Act & Assert
        assertTrue(AvailableFuels.findByName("unknown-fuel").isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureRequireByNameRejectsUnknownFuel() {
        // Arrange & Act
        AvailableFuels.requireByName("unknown-fuel");
    }
}
