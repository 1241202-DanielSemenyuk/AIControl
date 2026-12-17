package eapli.aisafe.flightRoute.domain;

import java.time.format.DateTimeFormatter;

import eapli.aisafe.airportmanagement.domain.Airport;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import org.junit.Assert;
import org.junit.Test;

import java.time.*;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;

public class FlightRouteTest {

	@Test
	public void ensureFlightRouteCanBeCreatedWithSchedules() {
		final Airport startAirport = mock(Airport.class);
		final Airport endAirport = mock(Airport.class);
		final AirTransportCompany company = mock(AirTransportCompany.class);

		final FlightRoute route = new FlightRoute(
				new RouteCode("TP123"),
				new LoadType(LoadType.Type.MIXED),
				new RouteType(RouteType.Type.REGULAR),
				new ActivationDate("30/05/2026"),
				new DeactivationDate("31/05/2026"),
				startAirport,
				endAirport,
				company,
				List.of(new Schedule(DayOfWeek.MONDAY, 8, 0)));

		assertNotNull(route);
		assertEquals("TP123", route.routeCode().code());
		assertSame(startAirport, route.startAirport());
		assertSame(endAirport, route.endAirport());
		assertSame(company, route.airTransportCompany());
		assertEquals(1, route.scheduledRouteDates().size());
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureRegularRouteRequiresSchedules() {
		final Airport startAirport = mock(Airport.class);
		final Airport endAirport = mock(Airport.class);
		final AirTransportCompany company = mock(AirTransportCompany.class);

		new FlightRoute(
				new RouteCode("TP124"),
				new LoadType(LoadType.Type.MIXED),
				new RouteType(RouteType.Type.REGULAR),
				new ActivationDate("30/05/2026"),
				null,
				startAirport,
				endAirport,
				company,
				List.of());
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureRegularRouteRejectsCharterSchedule() {
		final Airport startAirport = mock(Airport.class);
		final Airport endAirport = mock(Airport.class);
		final AirTransportCompany company = mock(AirTransportCompany.class);

		final FlightRoute route = new FlightRoute(
				new RouteCode("TP124"),
				new LoadType(LoadType.Type.MIXED),
				new RouteType(RouteType.Type.REGULAR),
				new ActivationDate("30/05/2026"),
				null,
				startAirport,
				endAirport,
				company,
				List.of(new Schedule(DayOfWeek.MONDAY, 8, 0)));

		route.addScheduledRouteDate(new Schedule(LocalDate.now(), 10, 0));
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureCharterRouteRejectsRegularSchedule() {
		final Airport startAirport = mock(Airport.class);
		final Airport endAirport = mock(Airport.class);
		final AirTransportCompany company = mock(AirTransportCompany.class);

		final FlightRoute route = new FlightRoute(
				new RouteCode("TP124"),
				new LoadType(LoadType.Type.MIXED),
				new RouteType(RouteType.Type.CHARTER),
				new ActivationDate("30/05/2026"),
				null,
				startAirport,
				endAirport,
				company,
				List.of());

		route.addScheduledRouteDate(new Schedule(DayOfWeek.MONDAY, 10, 0));
	}

	@Test
	public void ensureIsDateInScheduleReturnsTrueForValidCharterDate() {
		final Airport startAirport = mock(Airport.class);
		final Airport endAirport = mock(Airport.class);
		final AirTransportCompany company = mock(AirTransportCompany.class);

		LocalDate charterDate = LocalDate.now().plusDays(2);

		final FlightRoute route = new FlightRoute(
				new RouteCode("TP124"),
				new LoadType(LoadType.Type.MIXED),
				new RouteType(RouteType.Type.CHARTER),
				new ActivationDate(
						LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))),
				null,
				startAirport,
				endAirport,
				company,
				List.of());
		route.addScheduledRouteDate(new Schedule(charterDate, 10, 0));

		Assert.assertTrue(route.isDateInSchedule(charterDate));
	}

	@Test
	public void ensureIsDateInScheduleReturnsTrueForValidRegularDay() {
		final Airport startAirport = mock(Airport.class);
		final Airport endAirport = mock(Airport.class);
		final AirTransportCompany company = mock(AirTransportCompany.class);

		LocalDate testDate = LocalDate.now().plusDays(2);
		DayOfWeek day = testDate.getDayOfWeek();

		final FlightRoute route = new FlightRoute(
				new RouteCode("TP125"),
				new LoadType(LoadType.Type.MIXED),
				new RouteType(RouteType.Type.REGULAR),
				new ActivationDate(
						LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))),
				null,
				startAirport,
				endAirport,
				company,
				List.of(new Schedule(day, 10, 0)));

		Assert.assertTrue(route.isDateInSchedule(testDate));
	}

	@Test
	public void ensureIsDateInScheduleReturnsFalseForInactiveRoute() {
		final Airport startAirport = mock(Airport.class);
		final Airport endAirport = mock(Airport.class);
		final AirTransportCompany company = mock(AirTransportCompany.class);

		LocalDate pastDate = LocalDate.now().minusDays(5);

		final FlightRoute route = new FlightRoute(
				new RouteCode("TP126"),
				new LoadType(LoadType.Type.MIXED),
				new RouteType(RouteType.Type.REGULAR),
				new ActivationDate(LocalDate.now().plusDays(1)
						.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))),
				null,
				startAirport,
				endAirport,
				company,
				List.of(new Schedule(pastDate.getDayOfWeek(), 10, 0)));

		Assert.assertFalse(route.isDateInSchedule(pastDate));
	}
}
