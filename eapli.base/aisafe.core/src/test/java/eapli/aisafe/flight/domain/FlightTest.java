package eapli.aisafe.flight.domain;

import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.flightRoute.domain.FlightRoute;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import org.junit.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import java.time.LocalDateTime;

import eapli.aisafe.flight.domain.FlightPlanContent;
import eapli.aisafe.registerweatherdata.domain.WeatherData;
import java.util.HashSet;
import java.util.Set;
import static org.junit.Assert.*;

public class FlightTest {

    @Test
    public void ensureFlightStoresIdentityAndDependencies() {
        FlightRoute route = mock(FlightRoute.class);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        final Flight flight = new Flight(
                new FlightDesignator("TP1234"),
                route,
                pilot,
                aircraft
        );

        assertNotNull(flight);
        assertEquals("TP1234", flight.identity().designator());
        assertEquals(route, flight.route());
        assertEquals(pilot, flight.pilot());
        assertEquals(aircraft, flight.aircraft());
        assertTrue(flight.flightPlans().isEmpty());
    }

    @Test
    public void ensureFlightCanAcceptAdditionalFlightPlans() {
        FlightRoute route = mock(FlightRoute.class);
        when(route.isDateInSchedule(any())).thenReturn(true);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        final Flight flight = new Flight(
                new FlightDesignator("TP1234"),
                route,
                pilot,
                aircraft
        );

        flight.addFlightPlan(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);

        assertEquals(1, flight.flightPlans().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureDuplicateFlightPlanCannotBeAddedTwice() {
        FlightRoute route = mock(FlightRoute.class);
        when(route.isDateInSchedule(any())).thenReturn(true);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        final Flight flight = new Flight(
                new FlightDesignator("TP1234"),
                route,
                pilot,
                aircraft
        );

        LocalDateTime now = LocalDateTime.now();
        flight.addFlightPlan(now, "DSL", FlightPlanContent.Type.JSON);
        flight.addFlightPlan(now, "DSL", FlightPlanContent.Type.JSON);
    }

    @Test
    public void ensureSameAsUsesDesignatorIdentity() {
        FlightRoute route = mock(FlightRoute.class);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        final Flight left = new Flight(
                new FlightDesignator("TP1234"),
                route,
                pilot,
                aircraft
        );
        final Flight right = new Flight(
                new FlightDesignator("tp1234"),
                route,
                pilot,
                aircraft
        );

        assertTrue(left.sameAs(right));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAddFlightPlanFailsWhenRouteInactive() {
        FlightRoute route = mock(FlightRoute.class);
        when(route.isDateInSchedule(any())).thenReturn(false);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        final Flight flight = new Flight(
                new FlightDesignator("TP1234"),
                route,
                pilot,
                aircraft
        );

        flight.addFlightPlan(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);
    }

    @Test
    public void ensureFlightPlanCanBeApproved() {
        FlightRoute route = mock(FlightRoute.class);
        when(route.isDateInSchedule(any())).thenReturn(true);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        final Flight flight = new Flight(
                new FlightDesignator("TP1234"),
                route,
                pilot,
                aircraft
        );

        flight.addFlightPlan(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);
        FlightPlan plan = flight.flightPlans().iterator().next();

        assertEquals(FlightPlanState.State.DRAFT.toString(), plan.state());
        assertNull(flight.approvedFlightPlan());

        flight.approveFlightPlan(plan);

        assertEquals(FlightPlanState.State.APPROVED.toString(), plan.state());
        assertEquals(plan, flight.approvedFlightPlan());
    }


    @Test(expected = IllegalStateException.class)
    public void ensureFlightPlanDoesNotAcceptTwoApprovedFlightPlan() {
        FlightRoute route = mock(FlightRoute.class);
        when(route.isDateInSchedule(any())).thenReturn(true);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        final Flight flight = new Flight(
                new FlightDesignator("TP1234"),
                route,
                pilot,
                aircraft
        );

        flight.addFlightPlan(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);
        FlightPlan plan = flight.flightPlans().iterator().next();

        assertEquals(FlightPlanState.State.DRAFT.toString(), plan.state());
        assertNull(flight.approvedFlightPlan());

        flight.approveFlightPlan(plan);

        assertEquals(FlightPlanState.State.APPROVED.toString(), plan.state());
        assertEquals(plan, flight.approvedFlightPlan());

        flight.addFlightPlan(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);
    }


    @Test(expected = IllegalStateException.class)
    public void ensureFlightPlanDoesNotRejectFlightPlanAfterHavingOneApprovedFlightPlan() {
        FlightRoute route = mock(FlightRoute.class);
        when(route.isDateInSchedule(any())).thenReturn(true);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        final Flight flight = new Flight(
                new FlightDesignator("TP1234"),
                route,
                pilot,
                aircraft
        );

        FlightPlan approved =flight.addFlightPlan(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);
        FlightPlan rejected  =flight.addFlightPlan(LocalDateTime.now(), "DSL2", FlightPlanContent.Type.JSON);


        assertEquals(FlightPlanState.State.DRAFT.toString(), approved.state());
        assertNull(flight.approvedFlightPlan());

        flight.approveFlightPlan(approved);

        assertEquals(FlightPlanState.State.APPROVED.toString(), approved.state());
        assertEquals(approved, flight.approvedFlightPlan());

        flight.rejectFlightPlan(rejected);
    }

    @Test
    public void ensureFlightPlanCanBeRejected() {
        FlightRoute route = mock(FlightRoute.class);
        when(route.isDateInSchedule(any())).thenReturn(true);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        final Flight flight = new Flight(
                new FlightDesignator("TP1234"),
                route,
                pilot,
                aircraft
        );

        flight.addFlightPlan(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);
        FlightPlan plan = flight.flightPlans().iterator().next();

        flight.rejectFlightPlan(plan);

        assertEquals(FlightPlanState.State.REJECTED.toString(), plan.state());
        assertNull(flight.approvedFlightPlan());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureApproveUnrelatedFlightPlanThrowsException() {
        FlightRoute route = mock(FlightRoute.class);
        when(route.isDateInSchedule(any())).thenReturn(true);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        final Flight flight = new Flight(
                new FlightDesignator("TP1234"),
                route,
                pilot,
                aircraft
        );

        FlightPlan unrelated = FlightPlan.create(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);
        flight.approveFlightPlan(unrelated);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureRejectUnrelatedFlightPlanThrowsException() {
        FlightRoute route = mock(FlightRoute.class);
        when(route.isDateInSchedule(any())).thenReturn(true);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        final Flight flight = new Flight(
                new FlightDesignator("TP1234"),
                route,
                pilot,
                aircraft
        );

        FlightPlan unrelated = FlightPlan.create(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);
        flight.rejectFlightPlan(unrelated);
    }

    @Test(expected = IllegalStateException.class)
    public void ensureCannotApproveNonDraftFlightPlan() {
        FlightRoute route = mock(FlightRoute.class);
        when(route.isDateInSchedule(any())).thenReturn(true);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        final Flight flight = new Flight(
                new FlightDesignator("TP1234"),
                route,
                pilot,
                aircraft
        );

        flight.addFlightPlan(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);
        FlightPlan plan = flight.flightPlans().iterator().next();

        flight.approveFlightPlan(plan);
        flight.approveFlightPlan(plan);
    }

    @Test
    public void ensureFlightWithNoFlightPlansIsNotPending() {
        FlightRoute route = mock(FlightRoute.class);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);
        Flight flight = new Flight(new FlightDesignator("TP100"), route, pilot, aircraft);

        assertFalse("Should not be pending when no flights exist", flight.isPending());
    }

    @Test
    public void ensureFlightWithRejectedFlightPlanIsNotPending() {
        FlightRoute route = mock(FlightRoute.class);
        when(route.isDateInSchedule(any())).thenReturn(true);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        Flight flight = new Flight(new FlightDesignator("TP100"), route, pilot, aircraft);
        flight.addFlightPlan(LocalDateTime.now().plusDays(1), "DSL REJECTED", FlightPlanContent.Type.JSON);
        FlightPlan fp = flight.flightPlans().iterator().next();
        flight.rejectFlightPlan(fp);

        assertFalse("Should not be pending when flight plan is rejected", flight.isPending());
    }

    @Test
    public void ensureFlightWithApprovedPastFlightPlanIsNotPending() {
        FlightRoute route = mock(FlightRoute.class);
        when(route.isDateInSchedule(any())).thenReturn(true);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        Flight flight = new Flight(new FlightDesignator("TP101"), route, pilot, aircraft);
        flight.addFlightPlan(LocalDateTime.now().minusDays(1), "DSL PAST", FlightPlanContent.Type.JSON);
        FlightPlan fp = flight.flightPlans().iterator().next();
        flight.approveFlightPlan(fp);

        assertFalse("Should not be pending when approved flight plan is before now", flight.isPending());
    }

    @Test
    public void ensureFlightWithApprovedFutureFlightPlanIsPending() {
        FlightRoute route = mock(FlightRoute.class);
        when(route.isDateInSchedule(any())).thenReturn(true);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        Flight flight = new Flight(new FlightDesignator("TP102"), route, pilot, aircraft);
        flight.addFlightPlan(LocalDateTime.now().plusDays(1), "DSL FUTURE", FlightPlanContent.Type.JSON);
        FlightPlan fp = flight.flightPlans().iterator().next();
        flight.approveFlightPlan(fp);

        assertTrue("Should be pending when approved flight plan is after now", flight.isPending());
    }

    @Test
    public void ensureFlightWithDraftFlightPlanIsPending() {
        FlightRoute route = mock(FlightRoute.class);
        when(route.isDateInSchedule(any())).thenReturn(true);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        Flight flight = new Flight(new FlightDesignator("TP103"), route, pilot, aircraft);
        flight.addFlightPlan(LocalDateTime.now().plusDays(1), "DSL DRAFT", FlightPlanContent.Type.JSON);
        
        assertTrue("Should be pending when flight plan is in draft state", flight.isPending());
    }

    @Test
    public void ensureFlightCanAddWeatherData() throws Exception {
        FlightRoute route = mock(FlightRoute.class);
        when(route.isDateInSchedule(any())).thenReturn(true);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        final Flight flight = new Flight(
                new FlightDesignator("TP1234"),
                route,
                pilot,
                aircraft
        );

        FlightPlan plan = flight.addFlightPlan(LocalDateTime.now(), "DSL", FlightPlanContent.Type.JSON);
        
        java.lang.reflect.Field idField = FlightPlan.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(plan, 1L);

        Set<WeatherData> wd = new HashSet<>();
        wd.add(mock(WeatherData.class));
        flight.addWeatherInformation(plan.id(), wd);
        
        assertEquals(1, plan.weatherDataList().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureFlightAddWeatherDataFailsIfFlightPlanNotFound() {
        FlightRoute route = mock(FlightRoute.class);
        Pilot pilot = mock(Pilot.class);
        Aircraft aircraft = mock(Aircraft.class);

        final Flight flight = new Flight(
                new FlightDesignator("TP1234"),
                route,
                pilot,
                aircraft
        );
        flight.addWeatherInformation(999L, new HashSet<>());
    }
}

