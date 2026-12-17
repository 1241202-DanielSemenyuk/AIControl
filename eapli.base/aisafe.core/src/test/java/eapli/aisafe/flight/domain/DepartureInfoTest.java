package eapli.aisafe.flight.domain;

import org.junit.Test;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;

public class DepartureInfoTest {

    @Test
    public void ensureDepartureInfoStoresData() {
        ZonedDateTime now = ZonedDateTime.now();
        DepartureInfo info = new DepartureInfo("LPPT", now);
        assertEquals("LPPT", info.airportCode());
        assertEquals(now, info.dateTime());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCodeCannotBeNull() {
        new DepartureInfo(null, ZonedDateTime.now());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCodeCannotBeEmpty() {
        new DepartureInfo("  ", ZonedDateTime.now());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureDateTimeCannotBeNull() {
        new DepartureInfo("LPPT", null);
    }

    @Test
    public void ensureEqualsAndHashCodeWork() {
        ZonedDateTime now = ZonedDateTime.now();
        DepartureInfo info1 = new DepartureInfo("LPPT", now);
        DepartureInfo info2 = new DepartureInfo("lppt ", now);
        DepartureInfo info3 = new DepartureInfo("LPPR", now);

        assertEquals(info1, info2);
        assertNotEquals(info1, info3);
        assertEquals(info1.hashCode(), info2.hashCode());
    }

    @Test
    public void ensureToStringWorks() {
        ZonedDateTime now = ZonedDateTime.now();
        DepartureInfo info = new DepartureInfo("LPPT", now);
        assertEquals("LPPT @ " + now, info.toString());
    }
}
