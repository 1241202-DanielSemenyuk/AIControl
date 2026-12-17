package eapli.aisafe.flight.domain;

import org.junit.Test;
import java.time.LocalDateTime;
import static org.junit.Assert.*;

public class DepartureTimeTest {

    @Test
    public void ensureDepartureTimeStoresData() {
        LocalDateTime time = LocalDateTime.now();
        DepartureTime dt = new DepartureTime(time);
        assertEquals(time, dt.time());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureTimeCannotBeNull() {
        new DepartureTime(null);
    }

    @Test
    public void ensureEqualsAndHashCodeWork() {
        LocalDateTime time = LocalDateTime.now();
        DepartureTime dt1 = new DepartureTime(time);
        DepartureTime dt2 = new DepartureTime(time);
        DepartureTime dt3 = new DepartureTime(time.plusDays(1));

        assertEquals(dt1, dt2);
        assertNotEquals(dt1, dt3);
        assertEquals(dt1.hashCode(), dt2.hashCode());
    }

    @Test
    public void ensureToStringWorks() {
        LocalDateTime time = LocalDateTime.now();
        DepartureTime dt = new DepartureTime(time);
        assertEquals(time.toString(), dt.toString());
    }
}
