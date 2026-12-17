package eapli.aisafe.registerweatherdata.domain;

import org.junit.Test;
import java.time.LocalDate;
import static org.junit.Assert.*;

public class DateTest {

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeNull() {
        new Date((LocalDate) null);
    }

    @Test
    public void ensureDateCanBeInTheFuture() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        String s = String.format("%02d/%02d/%04d", tomorrow.getDayOfMonth(), tomorrow.getMonthValue(), tomorrow.getYear());
        Date d = new Date(s);
        assertEquals(s, d.toString());
    }

    @Test
    public void ensureValidDateIsInstantiated() {
        Date d = new Date("01/01/2020");
        assertEquals("01/01/2020", d.toString());
    }
}

