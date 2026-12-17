package eapli.aisafe.flight.domain;

import eapli.aisafe.flight.domain.FlightPlanContent;
import org.junit.Test;
import java.time.LocalDateTime;
import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import java.util.HashSet;
import java.util.Set;
import eapli.aisafe.registerweatherdata.domain.WeatherData;

public class FlightPlanTest {

    @Test
    public void ensureNewFlightPlanStoresDataCorrectly() {
        final LocalDateTime time = LocalDateTime.now();
        final DepartureTime deptTime = new DepartureTime(time);
        final FlightPlanContent content = new FlightPlanContent("Sample DSL", FlightPlanContent.Type.JSON);

        final FlightPlan plan = FlightPlan.create(time, content.content(), FlightPlanContent.Type.JSON);

        assertNotNull(plan);
        assertEquals(FlightPlanState.State.DRAFT.name(), plan.state());
        assertEquals(deptTime, plan.departureTime());
        assertEquals("Sample DSL", plan.content());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureFlightPlanCannotBeCreatedWithNullDepartureTime() {
        FlightPlan.create(null, "DSL", FlightPlanContent.Type.JSON);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureFlightPlanCannotBeCreatedWithNullContent() {
        FlightPlan.create(LocalDateTime.now(), null, FlightPlanContent.Type.JSON);
    }

    @Test
    public void ensureFlightPlanCanBeApproved() {
        FlightPlan plan = FlightPlan.create(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);
        plan.approve();
        assertEquals(FlightPlanState.State.APPROVED.name(), plan.state());
    }

    @Test
    public void ensureFlightPlanCanBeRejected() {
        FlightPlan plan = FlightPlan.create(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);
        plan.reject();
        assertEquals(FlightPlanState.State.REJECTED.name(), plan.state());
    }

    @Test(expected = IllegalStateException.class)
    public void ensureFlightPlanCannotBeApprovedIfNotDraft() {
        FlightPlan plan = FlightPlan.create(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);
        plan.reject();
        plan.approve(); // Should throw
    }

    @Test(expected = IllegalStateException.class)
    public void ensureFlightPlanCannotBeRejectedIfNotDraft() {
        FlightPlan plan = FlightPlan.create(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);
        plan.approve();
        plan.reject(); // Should throw
    }

    @Test
    public void ensureFlightPlanCanAddWeatherData() {
        FlightPlan plan = FlightPlan.create(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);
        Set<WeatherData> wd = new HashSet<>();
        wd.add(mock(WeatherData.class));
        plan.addWeatherInformation(wd);
        assertEquals(1, plan.weatherDataList().size());
    }

    @Test(expected = IllegalStateException.class)
    public void ensureFlightPlanCannotAddWeatherDataIfNotDraft() {
        FlightPlan plan = FlightPlan.create(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);
        plan.approve();
        Set<WeatherData> wd = new HashSet<>();
        wd.add(mock(WeatherData.class));
        plan.addWeatherInformation(wd);
    }
}
