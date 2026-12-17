package eapli.aisafe.flight.domain;

import org.junit.Test;

import static org.junit.Assert.*;

public class FlightDesignatorTest {

    @Test
    public void ensureDesignatorIsNormalizedToUpperCase() {
        final FlightDesignator designator = new FlightDesignator("tp1234");

        assertEquals("TP1234", designator.designator());
        assertEquals("TP1234", designator.toString());
    }

    @Test
    public void ensureEqualDesignatorsCompareAsEqual() {
        final FlightDesignator left = new FlightDesignator("TP1234");
        final FlightDesignator right = new FlightDesignator("tp1234");

        assertEquals(left, right);
        assertEquals(0, left.compareTo(right));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureNullDesignatorIsRejected() {
        new FlightDesignator(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureInvalidFormatDesignatorIsRejected() {
        new FlightDesignator("A123");
    }
}

