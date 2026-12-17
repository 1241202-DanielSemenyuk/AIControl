package eapli.aisafe.flight.domain;

import org.junit.Test;
import static org.junit.Assert.*;

public class LoadTest {

    @Test
    public void ensureLoadStoresData() {
        Load load = new Load(150, 1200.50);
        assertEquals(150, load.passengers());
        assertEquals(1200.50, load.cargoKg(), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensurePassengersCannotBeNegative() {
        new Load(-1, 1000.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCargoCannotBeNegative() {
        new Load(150, -0.1);
    }

    @Test
    public void ensureEqualsAndHashCodeWork() {
        Load load1 = new Load(150, 1000.0);
        Load load2 = new Load(150, 1000.0);
        Load load3 = new Load(151, 1000.0);

        assertEquals(load1, load2);
        assertNotEquals(load1, load3);
        assertEquals(load1.hashCode(), load2.hashCode());
    }

    @Test
    public void ensureToStringWorks() {
        Load load = new Load(150, 1000.0);
        assertEquals("Load{passengers=150, cargoKg=1000.0}", load.toString());
    }
}
