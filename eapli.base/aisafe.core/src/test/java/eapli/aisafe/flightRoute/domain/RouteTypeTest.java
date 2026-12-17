package eapli.aisafe.flightRoute.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class RouteTypeTest {

	@Test
	public void ensureRouteTypeCanBeCreated() {
		final RouteType routeType = new RouteType(RouteType.Type.REGULAR);

		assertNotNull(routeType);
		assertEquals(RouteType.Type.REGULAR, routeType.type());
		assertEquals("REGULAR", routeType.value());
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureRouteTypeRejectsNull() {
		new RouteType(null);
	}
}
