package eapli.aisafe.flight.domain;

import org.junit.Test;
import static org.junit.Assert.*;

public class FlightPlanStateTest {

    @Test
    public void ensureFlightPlanStateStoresData() {
        FlightPlanState state = new FlightPlanState(FlightPlanState.State.DRAFT);
        assertEquals("DRAFT", state.value());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureStateCannotBeNull() {
        new FlightPlanState(null);
    }

    @Test
    public void ensureFromStringWorks() {
        assertEquals(FlightPlanState.State.APPROVED, FlightPlanState.State.fromString("approved"));
    }

    @Test
    public void ensureStateMethodWorks() {
        assertEquals("APPROVED", FlightPlanState.State.APPROVED.state());
    }

    @Test
    public void ensureEqualsAndHashCodeWork() {
        FlightPlanState s1 = new FlightPlanState(FlightPlanState.State.DRAFT);
        FlightPlanState s2 = new FlightPlanState(FlightPlanState.State.DRAFT);
        FlightPlanState s3 = new FlightPlanState(FlightPlanState.State.APPROVED);

        assertEquals(s1, s2);
        assertNotEquals(s1, s3);
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void ensureToStringWorks() {
        FlightPlanState s1 = new FlightPlanState(FlightPlanState.State.DRAFT);
        assertEquals("DRAFT", s1.toString());
    }
}
