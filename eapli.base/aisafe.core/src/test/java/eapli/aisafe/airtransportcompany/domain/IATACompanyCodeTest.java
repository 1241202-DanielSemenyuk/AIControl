package eapli.aisafe.airtransportcompany.domain;

import org.junit.Test;

import static org.junit.Assert.*;

public class IATACompanyCodeTest {

	@Test(expected = IllegalArgumentException.class)
	public void ensureCannotBeNull() {
		new IATACompanyCode(null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureCannotBeEmpty() {
		new IATACompanyCode(" ");
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureMustHaveTwoCharacters() {
		new IATACompanyCode("ABC");
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureMustContainOnlyLetters() {
		new IATACompanyCode("A1");
	}

	@Test
	public void ensureValidCodeIsNormalized() {
		IATACompanyCode code = new IATACompanyCode("ab");

		assertNotNull(code);
		assertEquals("AB", code.code());
		assertEquals("AB", code.toString());
	}
}


