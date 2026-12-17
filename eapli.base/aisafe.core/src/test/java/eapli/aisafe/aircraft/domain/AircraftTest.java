package eapli.aisafe.aircraft.domain;

import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AircraftTest {

	// External dependencies mocked
	private AirTransportCompany companyMock;
	private AircraftModel modelMock;
	private EngineModel engineMock;
	private Country countryMock;

	// Valid value objects for the tests
	private AircraftRegistration validRegistration;
	private CabinConfiguration validCabinConfig;
	private ManufacturingDate validMfgDate;

	@BeforeEach
	public void setUp() {
		// Common arrange for all tests (Mocks)
		companyMock = mock(AirTransportCompany.class);
		modelMock = mock(AircraftModel.class);
		engineMock = mock(EngineModel.class);
		countryMock = mock(Country.class);

		validRegistration = new AircraftRegistration("CS-TPA");
		validCabinConfig = new CabinConfiguration(10, 20, 150); // Total: 180 seats
		validMfgDate = new ManufacturingDate(LocalDate.now().minusYears(2));

		// Prepare the AircraftModel mock to simulate the "Happy Path"
		when(modelMock.compatibleEngines()).thenReturn(List.of(engineMock));
		when(modelMock.maxPassengerCapacity()).thenReturn(200); // Assuming 200 as the maximum capacity for this model
	}

	// =========================================================================
	// 1. TESTS FOR CRITICAL INVARIANTS (AC2 and AC6)
	// =========================================================================

	@Test
	public void ensureTotalSeatsCannotExceedModelCapacity() {
		// Arrange: The model supports only 100 seats
		when(modelMock.maxPassengerCapacity()).thenReturn(100);

		// Act & Assert: The current configuration has 180 seats; the constructor must reject it!
		assertThrows(IllegalArgumentException.class, () ->
						new Aircraft(validRegistration, companyMock, modelMock, engineMock, countryMock, validCabinConfig, validMfgDate),
				"The domain must reject a cabin configuration that exceeds the model's maximum capacity (AC2)."
		);
	}

	@Test
	public void ensureEngineModelMustBeCompatibleWithAircraftModel() {
		// Arrange: An engine that is not part of the mocked AircraftModel's compatible engines list
		EngineModel incompatibleEngine = mock(EngineModel.class);

		// Act & Assert
		assertThrows(IllegalArgumentException.class, () ->
						new Aircraft(validRegistration, companyMock, modelMock, incompatibleEngine, countryMock, validCabinConfig, validMfgDate),
				"The domain must reject engines not listed as compatible with the model (AC6)."
		);
	}

	// =========================================================================
	// 2. STRUCTURAL VALIDATION TESTS (Nulls)
	// =========================================================================

	@Test
	public void ensureAircraftCannotBeCreatedWithNullRegistration() {
		assertThrows(IllegalArgumentException.class, () ->
				new Aircraft(null, companyMock, modelMock, engineMock, countryMock, validCabinConfig, validMfgDate)
		);
	}

	@Test
	public void ensureAircraftCannotBeCreatedWithNullCompany() {
		assertThrows(IllegalArgumentException.class, () ->
				new Aircraft(validRegistration, null, modelMock, engineMock, countryMock, validCabinConfig, validMfgDate)
		);
	}

	@Test
	public void ensureAircraftCannotBeCreatedWithNullCabinConfig() {
		assertThrows(IllegalArgumentException.class, () ->
				new Aircraft(validRegistration, companyMock, modelMock, engineMock, countryMock, null, validMfgDate)
		);
	}

	// =========================================================================
	// 3. HAPPY PATH AND IDENTITY
	// =========================================================================

	@Test
	public void ensureAircraftIsCreatedWithValidParameters() {
		// Act
		Aircraft subject = new Aircraft(validRegistration, companyMock, modelMock, engineMock, countryMock, validCabinConfig, validMfgDate);

		// Assert
		assertNotNull(subject);
		assertEquals(validRegistration, subject.identity(), "The registration must be the primary identity of the Aircraft.");
		assertEquals(180, subject.cabinConfiguration().totalSeats());
		assertEquals("ACTIVE", subject.operationalStatus().status(), "The default status of a new aircraft must be ACTIVE (AC5).");
	}

	@Test
	public void ensureAircraftCanBeDecommissioned() {
		Aircraft subject = new Aircraft(validRegistration, companyMock, modelMock, engineMock, countryMock, validCabinConfig, validMfgDate);

		subject.decommission();

		assertEquals("RETIRED", subject.operationalStatus().status(), "The status must transition to RETIRED after decommission.");
	}

	@Test
	public void ensureAircraftSameAsDependsOnIdentity() {
		Aircraft subject1 = new Aircraft(new AircraftRegistration("CS-TPA"), companyMock, modelMock, engineMock, countryMock, validCabinConfig, validMfgDate);
		Aircraft subject2 = new Aircraft(new AircraftRegistration("CS-TPA"), companyMock, modelMock, engineMock, countryMock, validCabinConfig, validMfgDate);
		Aircraft subject3 = new Aircraft(new AircraftRegistration("CS-XXX"), companyMock, modelMock, engineMock, countryMock, validCabinConfig, validMfgDate);

		assertTrue(subject1.sameAs(subject2), "Aircraft with the same registration should be considered the same.");
		assertFalse(subject1.sameAs(subject3), "Aircraft with different registrations should not be the same.");
	}
}