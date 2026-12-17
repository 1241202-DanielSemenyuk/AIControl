package eapli.aisafe.registerweatherdata.domain;

import org.junit.Test;
import static org.junit.Assert.*;

public class WindDirectionTest {

    @Test(expected = IllegalArgumentException.class)
    public void ensureDirectionCannotExceedLowerLimit() {
        new WindDirection(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureDirectionCannotExceedUpperLimit() {
        new WindDirection(360);
    }

    @Test
    public void ensureValidWindDirectionIsInstantiated() {
        WindDirection wd = new WindDirection(45);
        assertEquals(45.0, wd.getDirection(), 0.0);
    }
}

