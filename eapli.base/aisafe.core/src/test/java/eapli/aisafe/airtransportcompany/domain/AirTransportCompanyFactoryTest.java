package eapli.aisafe.airtransportcompany.domain;

import eapli.aisafe.airtransportcompany.DTO.AirTransportCompanyDTO;
import org.junit.Test;

import static org.junit.Assert.*;

public class AirTransportCompanyFactoryTest {

	@Test(expected = IllegalArgumentException.class)
	public void ensureBuildCompanyNameRejectsNullDTO() {
		new AirTransportCompanyFactory().buildCompanyName(null);
	}

	@Test
	public void ensureBuildsAllVOsAndEntity() {
		AirTransportCompanyDTO dto = new AirTransportCompanyDTO("iberia AIRLINES","ib","IBC");

		AirTransportCompanyFactory factory = new AirTransportCompanyFactory();

		CompanyName name = factory.buildCompanyName(dto);
		IATACompanyCode iata = factory.buildIATACompanyCode(dto);
		ICAOCompanyCode icao = factory.buildICAOCompanyCode(dto);

		assertNotNull(name);
		assertNotNull(iata);
		assertNotNull(icao);

		AirTransportCompany atc = factory.buildAirTransportCompany(name,iata,icao);
		assertNotNull(atc);
		assertEquals(name, atc.name());
		assertEquals(iata, atc.iataCode());
		assertEquals(icao, atc.icaoCode());
	}
}

