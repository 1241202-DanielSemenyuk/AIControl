package eapli.aisafe.flightRoute.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class LoadTypeTest {

	@Test
	public void ensureLoadTypeCanBeCreated() {
		final LoadType loadType = new LoadType(LoadType.Type.MIXED);

		assertNotNull(loadType);
		assertEquals(LoadType.Type.MIXED, loadType.type());
		assertEquals("MIXED", loadType.value());
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureLoadTypeRejectsNull() {
		new LoadType(null);
	}
}
