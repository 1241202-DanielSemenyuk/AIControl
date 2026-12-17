package eapli.aisafe.flightRoute.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class RouteCodeTest {

	@Test
	public void ensureRouteCodeIsNormalized() {
		final RouteCode code = new RouteCode("tp123");

		assertNotNull(code);
		assertEquals("TP123", code.code());
		assertEquals("TP123", code.toString());
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureRouteCodeRejectsInvalidFormat() {
		new RouteCode("T12345");
	}
}
