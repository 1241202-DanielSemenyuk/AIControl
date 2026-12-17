package eapli.aisafe.aircraft.domain.services;

import java.time.LocalDate;
import java.util.List;

import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.aircraft.domain.AircraftRegistration;
import eapli.aisafe.aircraft.domain.CabinConfiguration;
import eapli.aisafe.aircraft.domain.ManufacturingDate;
import eapli.aisafe.aircraft.domain.OperationalStatus;
import eapli.aisafe.aircraft.domain.service.DecommissionAircraftService;
import eapli.aisafe.flight.repositories.FlightRepository;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class DecommissionAircraftServiceTest {

	private Aircraft buildAircraft() {
		final AircraftRegistration reg = new AircraftRegistration("REG-1");
		final eapli.aisafe.airtransportcompany.domain.AirTransportCompany company = mock(eapli.aisafe.airtransportcompany.domain.AirTransportCompany.class);
		final eapli.aisafe.registeraircraftmodel.domain.AircraftModel model = mock(eapli.aisafe.registeraircraftmodel.domain.AircraftModel.class);
		final eapli.aisafe.enginemodelmanagement.domain.EngineModel engine = mock(eapli.aisafe.enginemodelmanagement.domain.EngineModel.class);
		final eapli.aisafe.countrymanagement.domain.Country country = mock(eapli.aisafe.countrymanagement.domain.Country.class);
		final CabinConfiguration cabin = new CabinConfiguration(0,0,180);
		final ManufacturingDate mfg = new ManufacturingDate(LocalDate.now().minusYears(1));

		// configure model mock to accept the engine and have sufficient capacity
		when(model.compatibleEngines()).thenReturn(List.of(engine));
		when(model.maxPassengerCapacity()).thenReturn(200);

		return new Aircraft(reg, company, model, engine, country, cabin, mfg);
	}

	@Test
	public void ensureServiceCanBeCreated() {
		FlightRepository repo = mock(FlightRepository.class);
		DecommissionAircraftService subject = new DecommissionAircraftService(repo);

		assertTrue(subject != null);
	}

	@Test
	public void ensureServiceReturnsTrueWhenThereAreNoPendingFlights() {
		FlightRepository repo = mock(FlightRepository.class);
		Aircraft aircraft = buildAircraft();
		when(repo.findNoPendingFlightsByAircraft(aircraft)).thenReturn(true);

		DecommissionAircraftService subject = new DecommissionAircraftService(repo);

		assertTrue(subject.verifyNoPendingFlights(aircraft));
		verify(repo).findNoPendingFlightsByAircraft(aircraft);
	}

	@Test
	public void ensureServiceReturnsFalseWhenThereArePendingFlights() {
		FlightRepository repo = mock(FlightRepository.class);
		Aircraft aircraft = buildAircraft();
		when(repo.findNoPendingFlightsByAircraft(aircraft)).thenReturn(false);

		DecommissionAircraftService subject = new DecommissionAircraftService(repo);

		assertFalse(subject.verifyNoPendingFlights(aircraft));
		verify(repo).findNoPendingFlightsByAircraft(aircraft);
	}
}
