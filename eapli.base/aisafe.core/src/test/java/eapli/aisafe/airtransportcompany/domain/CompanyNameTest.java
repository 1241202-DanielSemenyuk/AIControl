package eapli.aisafe.airtransportcompany.domain;

import org.junit.Test;

import static org.junit.Assert.*;

public class CompanyNameTest {

	@Test(expected = IllegalArgumentException.class)
	public void ensureCannotBeNull() {
		new CompanyName(null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureCannotBeEmpty() {
		new CompanyName("   ");
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureCannotContainDigitsOrSymbols() {
		new CompanyName("Airline 123");
	}

	@Test
	public void ensureValidCompanyNameIsNormalizedAndEqualsEquivalent() {
		CompanyName a = new CompanyName("iberia AIRLINES");
		CompanyName b = new CompanyName("Iberia airlines");

		assertNotNull(a);
		// Normalization should make both instances equal
		assertEquals(a, b);
	}
}
