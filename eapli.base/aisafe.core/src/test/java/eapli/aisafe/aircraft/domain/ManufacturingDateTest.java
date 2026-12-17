package eapli.aisafe.aircraft.domain;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

public class ManufacturingDateTest {

    @Test
    public void ensureManufacturingDateCannotBeNull() {
        // Arrange, Act & Assert
        assertThrows(IllegalArgumentException.class, () -> new ManufacturingDate(null),
                "Domain must reject null manufacturing dates.");
    }

    @Test
    public void ensureManufacturingDateCannotBeInTheFuture() {
        // Arrange
        LocalDate futureDate = LocalDate.now().plusDays(10);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> new ManufacturingDate(futureDate),
                "Domain must reject manufacturing dates in the future (Critical Invariant AC7).");
    }

    @Test
    public void ensureValidManufacturingDateIsInstantiated() {
        // Arrange
        LocalDate pastDate = LocalDate.now().minusYears(5);

        // Act
        ManufacturingDate mfgDate = new ManufacturingDate(pastDate);

        // Assert
        assertNotNull(mfgDate);
        assertEquals(pastDate, mfgDate.date(), "The instantiated date must match the provided one.");
    }
}