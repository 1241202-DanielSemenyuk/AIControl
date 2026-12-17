package eapli.aisafe.flight.domain;

import org.junit.Test;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;

public class ArrivalInfoTest {

    @Test
    public void ensureArrivalInfoStoresData() {
        ZonedDateTime now = ZonedDateTime.now();
        ArrivalInfo info = new ArrivalInfo("LPPT", now);
        assertEquals("LPPT", info.airportCode());
        assertEquals(now, info.dateTime());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCodeCannotBeNull() {
        new ArrivalInfo(null, ZonedDateTime.now());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCodeCannotBeEmpty() {
        new ArrivalInfo("  ", ZonedDateTime.now());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureDateTimeCannotBeNull() {
        new ArrivalInfo("LPPT", null);
    }

    @Test
    public void ensureEqualsAndHashCodeWork() {
        ZonedDateTime now = ZonedDateTime.now();
        ArrivalInfo info1 = new ArrivalInfo("LPPT", now);
        ArrivalInfo info2 = new ArrivalInfo("lppt ", now);
        ArrivalInfo info3 = new ArrivalInfo("LPPR", now);

        assertEquals(info1, info2);
        assertNotEquals(info1, info3);
        assertEquals(info1.hashCode(), info2.hashCode());
    }

    @Test
    public void ensureToStringWorks() {
        ZonedDateTime now = ZonedDateTime.now();
        ArrivalInfo info = new ArrivalInfo("LPPT", now);
        assertEquals("LPPT @ " + now, info.toString());
    }
}
