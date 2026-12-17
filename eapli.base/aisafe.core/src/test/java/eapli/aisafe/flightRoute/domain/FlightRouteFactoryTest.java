package eapli.aisafe.flightRoute.domain;

import static java.time.DayOfWeek.MONDAY;

import eapli.aisafe.airportmanagement.domain.Airport;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.airtransportcompany.domain.CompanyName;
import eapli.aisafe.airtransportcompany.domain.IATACompanyCode;
import eapli.aisafe.airtransportcompany.domain.ICAOCompanyCode;
import eapli.aisafe.flightRoute.DTO.FlightRouteDTO;
import org.junit.Test;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;

public class FlightRouteFactoryTest {

	@Test
	public void ensureFactoryBuildsFlightRouteFromDto() {
		final Airport startAirport = mock(Airport.class);
		final Airport endAirport = mock(Airport.class);
		final AirTransportCompany company = new AirTransportCompany(
				new CompanyName("Tap Portugal"),
				new IATACompanyCode("TP"),
				new ICAOCompanyCode("TAP")
		) {
			@Override
			public Long identity() {
				return 99L;
			}
		};

		final Map<Airport, Airport> airports = new HashMap<>();
		airports.put(startAirport, endAirport);

		final Calendar activationDate = Calendar.getInstance();
		activationDate.clear();
		activationDate.set(2026, Calendar.MAY, 30, 0, 0, 0);

		final Calendar deactivationDate = Calendar.getInstance();
		deactivationDate.clear();
		deactivationDate.set(2026, Calendar.MAY, 31, 0, 0, 0);

		final FlightRouteDTO dto = new FlightRouteDTO(
				1L,
				2L,
				"MIXED",
				"REGULAR",
				activationDate,
				deactivationDate,
				List.of("MONDAY 08:30", "WEDNESDAY 13:15")
		);

		final FlightRoute route = new FlightRouteFactory(dto, "TP1", airports, company).build();

		assertNotNull(route);
		assertEquals("TP1", route.routeCode().code());
		assertEquals(LoadType.Type.MIXED, route.loadType().type());
		assertEquals(RouteType.Type.REGULAR, route.routeType().type());
		assertEquals("30/05/2026", route.activationDate().toString());
		assertEquals("31/05/2026", route.deactivationDate().toString());
		assertSame(startAirport, route.startAirport());
		assertSame(endAirport, route.endAirport());
		assertSame(company, route.airTransportCompany());
		assertEquals(2, route.scheduledRouteDates().size());
		assertEquals(MONDAY, route.scheduledRouteDates().get(0).weekDay());
	}
}
