package eapli.aisafe.flightRoute.domain;

import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class ActivationDateTest {

	@Test
	public void ensureActivationDateParsesString() {
		final ActivationDate date = new ActivationDate("30/05/2026");

		assertNotNull(date);
		assertEquals(LocalDate.of(2026, 5, 30), date.date());
		assertEquals("30/05/2026", date.toString());
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureActivationDateRejectsEmptyString() {
		new ActivationDate(" ");
	}
}
