package eapli.aisafe.aircraft.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AircraftRegistrationTest {

    @Test
    public void ensureCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () -> new AircraftRegistration(null));
    }

    @Test
    public void ensureCannotBeEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new AircraftRegistration(""));
        assertThrows(IllegalArgumentException.class, () -> new AircraftRegistration("   "));
    }

    @Test
    public void ensureValidRegistrationIsInstantiated() {
        // Arrange
        String validReg = "CS-TPA";

        // Act
        AircraftRegistration registration = new AircraftRegistration(validReg);

        // Assert
        assertNotNull(registration);
        assertEquals(validReg, registration.registrationNumber());
    }
}