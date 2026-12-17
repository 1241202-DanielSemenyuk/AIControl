package eapli.aisafe.aircraft.application;

import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

import eapli.aisafe.aircraft.DTO.AircraftDTO;
import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.aircraft.domain.AircraftRegistration;
import eapli.aisafe.aircraft.domain.CabinConfiguration;
import eapli.aisafe.aircraft.domain.ManufacturingDate;
import eapli.aisafe.aircraft.domain.OperationalStatus;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.countrymanagement.domain.Country;
import java.time.LocalDate;
import eapli.aisafe.aircraft.repositories.AircraftRepository;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class DecommissionAircraftControllerTest {

	private Aircraft buildAircraft() {
		final AircraftRegistration reg = new AircraftRegistration("REG-7");
		final AirTransportCompany company = mock(AirTransportCompany.class);
		final AircraftModel model = mock(AircraftModel.class);
		final EngineModel engine = mock(EngineModel.class);


		List<EngineModel> compatibleList = Collections.singletonList(engine);
		when(model.compatibleEngines()).thenReturn(compatibleList);


		when(model.maxPassengerCapacity()).thenReturn(200);

		final Country country = mock(Country.class);
		final CabinConfiguration cabin = new CabinConfiguration(10, 10, 160);
		final ManufacturingDate mfg = new ManufacturingDate(LocalDate.now().minusYears(1));

		return new Aircraft(reg, company, model, engine, country, cabin, mfg);
	}

	@Test
	public void ensureCanBeCreated() {
		AuthorizationService authz = mock(AuthorizationService.class);
		RepositoryFactory repoFactory = mock(RepositoryFactory.class);

		assertTrue(new DecommissionAircraftController(authz, repoFactory) != null);
	}

	@Test
	public void ensureAircraftIsDecommissionedWhenNoPendingFlightsExist() {
		AuthorizationService authz = mock(AuthorizationService.class);
		AircraftRepository aircraftRepo = mock(AircraftRepository.class);
		FlightRepository flightRepo = mock(FlightRepository.class);
		TransactionalContext tx = mock(TransactionalContext.class);
		RepositoryFactory repoFactory = mock(RepositoryFactory.class);
		Aircraft aircraft = buildAircraft();

		when(repoFactory.newTransactionalContext()).thenReturn(tx);
		when(repoFactory.aircrafts(tx)).thenReturn(aircraftRepo);
		when(repoFactory.flights(tx)).thenReturn(flightRepo);
		when(aircraftRepo.ofIdentity(new AircraftRegistration("REG-7"))).thenReturn(Optional.of(aircraft));
		when(flightRepo.findNoPendingFlightsByAircraft(aircraft)).thenReturn(true);
		when(aircraftRepo.save(any(Aircraft.class))).thenAnswer(invocation -> invocation.getArgument(0));

		DecommissionAircraftController subject = new DecommissionAircraftController(authz, repoFactory);

		boolean result = subject.decommissionAircraft(new AircraftDTO(new AircraftRegistration("REG-7"), 180, "ACTIVE"));

		assertTrue(result);
		assertEquals("RETIRED", aircraft.operationalStatus().status());
		verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
		verify(tx).beginTransaction();
		verify(tx).commit();
		verify(tx).close();
		verify(aircraftRepo).save(aircraft);
	}

	@Test
	public void ensureAircraftIsNotDecommissionedWhenPendingFlightsExist() {
		AuthorizationService authz = mock(AuthorizationService.class);
		AircraftRepository aircraftRepo = mock(AircraftRepository.class);
		FlightRepository flightRepo = mock(FlightRepository.class);
		TransactionalContext tx = mock(TransactionalContext.class);
		RepositoryFactory repoFactory = mock(RepositoryFactory.class);
		Aircraft aircraft = buildAircraft();

		when(repoFactory.newTransactionalContext()).thenReturn(tx);
		when(repoFactory.aircrafts(tx)).thenReturn(aircraftRepo);
		when(repoFactory.flights(tx)).thenReturn(flightRepo);
		when(aircraftRepo.ofIdentity(new AircraftRegistration("REG-7"))).thenReturn(Optional.of(aircraft));
		when(flightRepo.findNoPendingFlightsByAircraft(aircraft)).thenReturn(false);

		DecommissionAircraftController subject = new DecommissionAircraftController(authz, repoFactory);

		boolean result = subject.decommissionAircraft(new AircraftDTO(new AircraftRegistration("REG-7"), 180, "ACTIVE"));

		assertFalse(result);
		assertEquals("ACTIVE", aircraft.operationalStatus().status());
		verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
		verify(tx).beginTransaction();
		verify(tx).rollback();
		verify(tx).close();
		verify(aircraftRepo, never()).save(any(Aircraft.class));
	}

	@Test
	public void ensureMissingAircraftTriggersRollback() {
		AuthorizationService authz = mock(AuthorizationService.class);
		AircraftRepository aircraftRepo = mock(AircraftRepository.class);
		FlightRepository flightRepo = mock(FlightRepository.class);
		TransactionalContext tx = mock(TransactionalContext.class);
		RepositoryFactory repoFactory = mock(RepositoryFactory.class);

		when(repoFactory.newTransactionalContext()).thenReturn(tx);
		when(repoFactory.aircrafts(tx)).thenReturn(aircraftRepo);
		when(repoFactory.flights(tx)).thenReturn(flightRepo);
		when(aircraftRepo.ofIdentity(new AircraftRegistration("REG-7"))).thenReturn(Optional.empty());

		DecommissionAircraftController subject = new DecommissionAircraftController(authz, repoFactory);

		try {
			subject.decommissionAircraft(new AircraftDTO(new AircraftRegistration("REG-7"), 180, "ACTIVE"));
			fail("Expected NoSuchElementException when aircraft is missing");
		} catch (NoSuchElementException e) {
			verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
			verify(tx).beginTransaction();
			verify(tx).rollback();
			verify(tx).close();
			verify(aircraftRepo, never()).save(any(Aircraft.class));
		}
	}
}
