package eapli.aisafe.flightRoute.domain.service;

import eapli.aisafe.airportmanagement.domain.Airport;
import eapli.aisafe.airportmanagement.repositories.AirportRepository;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.airtransportcompany.domain.IATACompanyCode;
import eapli.aisafe.flightRoute.DTO.FlightRouteDTO;
import eapli.aisafe.flightRoute.domain.FlightRoute;
import eapli.aisafe.flightRoute.repositories.FlightRouteRepository;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.Before;
import org.junit.Test;

import java.util.Calendar;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CreateFlightRouteServiceTest {

	private FlightRouteRepository routeRepo;
	private ATCCollaboratorRepository atcRepo;
	private AirportRepository airportRepo; // added
	private FlightRouteService service;
	private UserSession session;
	private SystemUser user;
	private ATCCollaborator collaborator;
	private AirTransportCompany company;

	@Before
	public void setUp() {
		routeRepo = mock(FlightRouteRepository.class);
		atcRepo = mock(ATCCollaboratorRepository.class);
		airportRepo = mock(AirportRepository.class); // added

		service = new FlightRouteService(routeRepo, atcRepo, airportRepo); // fixed

		session = mock(UserSession.class);
		user = mock(SystemUser.class);
		collaborator = mock(ATCCollaborator.class);
		company = mock(AirTransportCompany.class);

		when(session.authenticatedUser()).thenReturn(user);
		when(user.email()).thenReturn(EmailAddress.valueOf("collab@aisafe.com"));
		when(atcRepo.findByEmail("collab@aisafe.com")).thenReturn(Optional.of(collaborator));
		when(collaborator.airTransportCompany()).thenReturn(company);
		when(company.iataCode()).thenReturn(new IATACompanyCode("TP"));
		when(company.identity()).thenReturn(11L);
	}

	@Test
	public void ensureDelegatesSimilarRouteLookupToRepository() {
		final FlightRouteDTO dto = validDto();
		when(routeRepo.findSimilarRoutes(dto)).thenReturn(true);

		assertTrue(service.findSimilarRoutes(dto));
		verify(routeRepo).findSimilarRoutes(dto);
	}

	@Test
	public void ensureDelegatesDuplicateLookupToRepository() {
		final FlightRouteDTO dto = validDto();
		when(routeRepo.findDuplicate(dto)).thenReturn(false);

		assertFalse(service.findDuplicate(dto));
		verify(routeRepo).findDuplicate(dto);
	}

	@Test
	public void ensureGetAtcReturnsCompanyFromCollaborator() {
		assertEquals(company, service.getATC(Optional.of(session)));
		verify(atcRepo).findByEmail("collab@aisafe.com");
	}

	@Test
	public void ensureGenerateRouteCodeUsesCompanyIataAndExistingCount() {
		when(routeRepo.countByAirTransportCompanyId(11L)).thenReturn(3L);

		assertEquals("TP4", service.generateRouteCode(Optional.of(session)));
		verify(routeRepo).countByAirTransportCompanyId(11L);
	}

	@Test
	public void ensureGetAtcRejectsMissingSession() {
		assertThrows(IllegalArgumentException.class, () -> service.getATC(Optional.empty()));
	}


	@Test
	public void ensureCreateFlightRouteThrowsOnDuplicate() {
		final FlightRouteDTO dto = validDto();
		when(routeRepo.findDuplicate(dto)).thenReturn(true);

		assertThrows(IllegalStateException.class,
				() -> service.createFlightRoute(dto, Optional.of(session)));

		verify(routeRepo).findDuplicate(dto);
		verifyNoInteractions(airportRepo);
	}

	private FlightRouteDTO validDto() {
		final Calendar activationDate = Calendar.getInstance();
		activationDate.clear();
		activationDate.set(2026, Calendar.MAY, 30, 0, 0, 0);

		final Calendar deactivationDate = Calendar.getInstance();
		deactivationDate.clear();
		deactivationDate.set(2026, Calendar.MAY, 31, 0, 0, 0);

		return new FlightRouteDTO(1L, 2L, "MIXED", "REGULAR", activationDate, deactivationDate,
				List.of("MONDAY 08:30"));
	}
}