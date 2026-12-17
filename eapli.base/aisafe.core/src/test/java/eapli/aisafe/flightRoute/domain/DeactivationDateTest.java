package eapli.aisafe.flightRoute.domain;

import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class DeactivationDateTest {

	@Test
	public void ensureDeactivationDateParsesString() {
		final DeactivationDate date = new DeactivationDate("31/05/2026");

		assertNotNull(date);
		assertEquals(LocalDate.of(2026, 5, 31), date.date());
		assertEquals("31/05/2026", date.toString());
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureDeactivationDateRejectsEmptyString() {
		new DeactivationDate(" ");
	}
}
