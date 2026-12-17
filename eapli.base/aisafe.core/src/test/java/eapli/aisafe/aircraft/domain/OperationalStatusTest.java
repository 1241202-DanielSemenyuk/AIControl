package eapli.aisafe.aircraft.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class OperationalStatusTest {

	@Test
	public void ensureOperationalStatusCanBeCreatedWithValidValues() {
		// Arrange & Act
		OperationalStatus active = new OperationalStatus("ACTIVE");
		OperationalStatus retired = new OperationalStatus("RETIRED");

		// Assert
		assertEquals("ACTIVE", active.status());
		assertEquals("RETIRED", retired.status());
	}

	@Test
	public void ensureOperationalStatusRejectsNullValue() {
		// Arrange, Act & Assert (JUnit 5 style)
		assertThrows(IllegalArgumentException.class, () -> new OperationalStatus(null),
				"Should have rejected a null status.");
	}

	@Test
	public void ensureOperationalStatusRejectsInvalidValue() {
		// Arrange, Act & Assert (JUnit 5 style)
		assertThrows(IllegalArgumentException.class, () -> new OperationalStatus("BROKEN"),
				"Should have rejected a state that is not ACTIVE or RETIRED.");
	}
}