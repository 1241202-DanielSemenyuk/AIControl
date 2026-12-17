package eapli.aisafe.flightRoute.application;

import eapli.aisafe.airportmanagement.domain.Airport;
import eapli.aisafe.airportmanagement.repositories.AirportRepository;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.airtransportcompany.domain.IATACompanyCode;
import eapli.aisafe.flightRoute.DTO.FlightRouteDTO;
import eapli.aisafe.flightRoute.domain.FlightRoute;
import eapli.aisafe.flightRoute.domain.service.FlightRouteService;
import eapli.aisafe.flightRoute.repositories.FlightRouteRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Calendar;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class CreateFlightRouteControllerTest {

	private AuthorizationService authz;
	private RepositoryFactory repoFactory;
	private TransactionalContext transaction;
	private FlightRouteRepository flightRouteRepo;
	private AirportRepository airportRepo;
	private ATCCollaboratorRepository atcRepo;

	private CreateFlightRouteController controller;

	private UserSession session;
	private SystemUser systemUser;
	private ATCCollaborator collaborator;
	private AirTransportCompany company;
	private Airport startAirport;
	private Airport endAirport;

	@Before
	public void setUp() {
		authz = mock(AuthorizationService.class);
		repoFactory = mock(RepositoryFactory.class);
		transaction = mock(TransactionalContext.class);
		flightRouteRepo = mock(FlightRouteRepository.class);
		airportRepo = mock(AirportRepository.class);
		atcRepo = mock(ATCCollaboratorRepository.class);

		when(repoFactory.newTransactionalContext()).thenReturn(transaction);
		when(repoFactory.flightRoutes(transaction)).thenReturn(flightRouteRepo);
		when(repoFactory.airports()).thenReturn(airportRepo);
		when(repoFactory.atcCollaborators()).thenReturn(atcRepo);

		controller = new CreateFlightRouteController(authz, repoFactory);

		session = mock(UserSession.class);
		systemUser = mock(SystemUser.class);
		collaborator = mock(ATCCollaborator.class);
		company = mock(AirTransportCompany.class);
		startAirport = mock(Airport.class);
		endAirport = mock(Airport.class);

		when(authz.session()).thenReturn(Optional.of(session));
		when(session.authenticatedUser()).thenReturn(systemUser);
		when(systemUser.email()).thenReturn(EmailAddress.valueOf("collab@aisafe.com"));
		when(atcRepo.findByEmail("collab@aisafe.com")).thenReturn(Optional.of(collaborator));
		when(collaborator.airTransportCompany()).thenReturn(company);
		when(company.iataCode()).thenReturn(new IATACompanyCode("TP"));
		when(company.identity()).thenReturn(11L);

		when(startAirport.identity()).thenReturn(1L);
		when(endAirport.identity()).thenReturn(2L);
		when(airportRepo.ofIdentity(1L)).thenReturn(Optional.of(startAirport));
		when(airportRepo.ofIdentity(2L)).thenReturn(Optional.of(endAirport));

		when(flightRouteRepo.save(any(FlightRoute.class))).thenAnswer(invocation -> invocation.getArgument(0));
	}

	@Test
	public void ensureWholeUseCaseCreatesAndSavesFlightRoute() {
		final FlightRouteDTO dto = regularRouteDto();
		when(flightRouteRepo.findDuplicate(dto)).thenReturn(false);
		when(flightRouteRepo.countByAirTransportCompanyId(11L)).thenReturn(2L);

		final boolean result = controller.createFlightRoute(dto);

		assertTrue(result);
		verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
		verify(transaction).beginTransaction();
		verify(transaction).commit();
		verify(transaction).close();
		verify(flightRouteRepo).save(any(FlightRoute.class));

		final ArgumentCaptor<FlightRoute> captor = ArgumentCaptor.forClass(FlightRoute.class);
		verify(flightRouteRepo).save(captor.capture());
		final FlightRoute saved = captor.getValue();

		assertEquals("TP3", saved.routeCode().code());
		assertEquals(2, saved.scheduledRouteDates().size());
		assertSame(startAirport, saved.startAirport());
		assertSame(endAirport, saved.endAirport());
		assertSame(company, saved.airTransportCompany());
	}

	@Test
	public void ensureDuplicateRouteRollsBackTransaction() {
		final FlightRouteDTO dto = regularRouteDto();
		when(flightRouteRepo.findDuplicate(dto)).thenReturn(true);

		final boolean result = controller.createFlightRoute(dto);

		assertFalse(result);
		verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
		verify(transaction).beginTransaction();
		verify(transaction).rollback();
		verify(transaction).close();
		verify(flightRouteRepo, never()).save(any());
		verify(transaction, never()).commit();
		verifyNoInteractions(atcRepo, airportRepo);
	}

	private FlightRouteDTO regularRouteDto() {
		final Calendar activationDate = Calendar.getInstance();
		activationDate.clear();
		activationDate.set(2026, Calendar.MAY, 30, 0, 0, 0);

		final Calendar deactivationDate = Calendar.getInstance();
		deactivationDate.clear();
		deactivationDate.set(2026, Calendar.JUNE, 15, 0, 0, 0);

		return new FlightRouteDTO(
				1L,
				2L,
				"MIXED",
				"REGULAR",
				activationDate,
				deactivationDate,
				List.of("MONDAY 08:30", "WEDNESDAY 13:15")
		);
	}
}
