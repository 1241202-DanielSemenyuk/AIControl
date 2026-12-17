package eapli.aisafe.flight.domain;

import org.junit.Test;
import static org.junit.Assert.*;

public class FlightPlanContentTest {

    @Test
    public void ensureFlightPlanContentStoresData() {
        FlightPlanContent content = new FlightPlanContent("DSLContent", FlightPlanContent.Type.JSON);
        assertEquals("DSLContent", content.content());
        assertEquals(FlightPlanContent.Type.JSON, content.type());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureContentCannotBeNull() {
        new FlightPlanContent(null, FlightPlanContent.Type.JSON);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureContentCannotBeEmpty() {
        new FlightPlanContent("   ", FlightPlanContent.Type.JSON);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureTypeCannotBeNull() {
        new FlightPlanContent("DSLContent", null);
    }

    @Test
    public void ensureEqualsAndHashCodeWork() {
        FlightPlanContent c1 = new FlightPlanContent("DSL", FlightPlanContent.Type.JSON);
        FlightPlanContent c2 = new FlightPlanContent("DSL", FlightPlanContent.Type.JSON);
        FlightPlanContent c3 = new FlightPlanContent("DSL2", FlightPlanContent.Type.JSON);

        assertEquals(c1, c2);
        assertNotEquals(c1, c3);
        assertEquals(c1.hashCode(), c2.hashCode());
    }
}
