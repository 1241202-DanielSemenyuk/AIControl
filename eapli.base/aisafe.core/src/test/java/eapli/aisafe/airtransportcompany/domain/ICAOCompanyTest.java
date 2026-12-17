package eapli.aisafe.airtransportcompany.domain;

import org.junit.Test;

import static org.junit.Assert.*;

public class ICAOCompanyTest {

	@Test(expected = IllegalArgumentException.class)
	public void ensureCannotBeNull() {
		new ICAOCompanyCode(null);
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureCannotBeEmpty() {
		new ICAOCompanyCode(" ");
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureMustHaveBetweenTwoAndThreeCharacters() {
		new ICAOCompanyCode("A");
		new ICAOCompanyCode("ABCD");
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureMustContainOnlyLetters() {
		new ICAOCompanyCode("A1B");
	}

	@Test
	public void ensureValidCodeIsNormalized() {
		ICAOCompanyCode code = new ICAOCompanyCode("abC");

		assertNotNull(code);
		assertEquals("ABC", code.code());
		assertEquals("ABC", code.toString());
	}
}


