package eapli.aisafe.flight.domain;

import org.junit.Test;

import static org.junit.Assert.*;

public class LegTest {

    @Test
    public void ensureLegStoresDepartureArrivalAndFuelInformation() {
        final Leg leg = new Leg("OPO", "MAD", 4200.0, "kg");

        assertNotNull(leg);
        assertEquals("OPO", leg.departure());
        assertEquals("MAD", leg.arrival());
        assertEquals(Double.valueOf(4200.0), leg.fuelQuantity());
        assertEquals("kg", leg.fuelUnit());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureNullDepartureIsRejected() {
        new Leg(null, "MAD", 4200.0, "kg");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureBlankArrivalIsRejected() {
        new Leg("OPO", "   ", 4200.0, "kg");
    }
}

