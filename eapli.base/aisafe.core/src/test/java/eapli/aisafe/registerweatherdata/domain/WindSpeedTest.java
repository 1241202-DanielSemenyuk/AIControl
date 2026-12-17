package eapli.aisafe.registerweatherdata.domain;

import org.junit.Test;
import static org.junit.Assert.*;

public class WindSpeedTest {

    @Test(expected = IllegalArgumentException.class)
    public void ensureWindSpeedCannotBeNegative() {
        new WindSpeed(-1);
    }

    @Test
    public void ensureValidWindSpeedIsInstantiated() {
        WindSpeed ws0 = new WindSpeed(0);
        assertEquals(0.0, ws0.getWindSpeed(), 0.0);

        WindSpeed ws = new WindSpeed(12.5);
        assertEquals(12.5, ws.getWindSpeed(), 0.0);
    }
}

