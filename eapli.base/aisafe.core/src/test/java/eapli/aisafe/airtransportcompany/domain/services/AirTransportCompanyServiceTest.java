package eapli.aisafe.airtransportcompany.domain.services;

import eapli.aisafe.airtransportcompany.domain.*;
import eapli.aisafe.airtransportcompany.domain.service.AirTransportCompanyService;
import eapli.aisafe.airtransportcompany.repositories.AirTransportCompanyRepository;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AirTransportCompanyServiceTest {

	@Test
	public void ensureServiceDelegatesToRepository() {
		AirTransportCompanyRepository repo = mock(AirTransportCompanyRepository.class);

		AirTransportCompanyService service = new AirTransportCompanyService(repo);

		CompanyName name = new CompanyName("TestCo");
		IATACompanyCode iata = new IATACompanyCode("TC");
		ICAOCompanyCode icao = new ICAOCompanyCode("TCO");
		when(repo.verifyVOsUniqueness(name, iata, icao)).thenReturn(true);

		assertTrue(service.verifyVOsUniqueness(name, iata, icao));
		verify(repo).verifyVOsUniqueness(name, iata, icao);
	}

	@Test
	public void ensureServiceReturnsRepositoryDecision() {
		AirTransportCompanyRepository repo = mock(AirTransportCompanyRepository.class);

		AirTransportCompanyService service = new AirTransportCompanyService(repo);

		CompanyName name = new CompanyName("TestCo");
		IATACompanyCode iata = new IATACompanyCode("TC");
		ICAOCompanyCode icao = new ICAOCompanyCode("TCO");
		when(repo.verifyVOsUniqueness(name, iata, icao)).thenReturn(false);

		assertFalse(service.verifyVOsUniqueness(name, iata, icao));
		verify(repo).verifyVOsUniqueness(name, iata, icao);
	}
}


