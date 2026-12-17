package eapli.aisafe.aircraft.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CabinConfigurationTest {

	@Test
	public void ensureSeatsCannotBeNegative() {
		// Arrange, Act & Assert using JUnit 5 assertThrows
		assertThrows(IllegalArgumentException.class, () -> new CabinConfiguration(-1, 10, 100),
				"Domain must reject negative seats in first class.");

		assertThrows(IllegalArgumentException.class, () -> new CabinConfiguration(10, -5, 100),
				"Domain must reject negative seats in business class.");

		assertThrows(IllegalArgumentException.class, () -> new CabinConfiguration(10, 10, -50),
				"Domain must reject negative seats in economy class.");
	}

	@Test
	public void ensureAircraftMustHaveAtLeastOneSeat() {
		assertThrows(IllegalArgumentException.class, () -> new CabinConfiguration(0, 0, 0),
				"Domain must reject a configuration with zero total seats.");
	}

	@Test
	public void ensureTotalSeatsIsCalculatedCorrectly() {
		// Arrange
		CabinConfiguration config = new CabinConfiguration(10, 20, 150);

		// Act & Assert
		assertEquals(180, config.totalSeats(),
				"Total seats calculation must equal the sum of all classes (10+20+150 = 180).");
	}
}