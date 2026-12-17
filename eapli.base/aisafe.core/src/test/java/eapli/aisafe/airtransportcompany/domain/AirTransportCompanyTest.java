package eapli.aisafe.airtransportcompany.domain;

import org.junit.Test;

import static org.junit.Assert.*;

public class AirTransportCompanyTest {

	@Test
	public void ensureCanBeCreatedAndAccessorsWork() {
		CompanyName name = new CompanyName("TAP Portugal");
		IATACompanyCode iata = new IATACompanyCode("TP");
		ICAOCompanyCode icao = new ICAOCompanyCode("TAP");

		AirTransportCompany atc = new AirTransportCompany(name,iata,icao);

		assertNotNull(atc);
		assertEquals(name, atc.name());
		assertEquals(iata, atc.iataCode());
		assertEquals(icao, atc.icaoCode());
	}

	@Test
	public void ensureSameAsDependsOnIdentity() {
		AirTransportCompany subject = new AirTransportCompany(new CompanyName("A"), new IATACompanyCode("AA"), new ICAOCompanyCode("AAA")){
			@Override
			public Long identity() { return 5L; }
		};

		AirTransportCompany same = new AirTransportCompany(new CompanyName("A"), new IATACompanyCode("AA"), new ICAOCompanyCode("AAA")){
			@Override
			public Long identity() { return 5L; }
		};

		AirTransportCompany different = new AirTransportCompany(new CompanyName("A"), new IATACompanyCode("AA"), new ICAOCompanyCode("AAA")){
			@Override
			public Long identity() { return 6L; }
		};

		assertTrue(subject.sameAs(same));
		assertFalse(subject.sameAs(different));
	}
}

