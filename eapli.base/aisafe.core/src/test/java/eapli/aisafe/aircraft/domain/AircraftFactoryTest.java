package eapli.aisafe.aircraft.domain;

import java.util.List;

import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AircraftFactoryTest {

    private AirTransportCompany companyMock;
    private AircraftModel modelMock;
    private EngineModel engineMock;
    private Country countryMock;

    @BeforeEach
    public void setUp() {
        companyMock = mock(AirTransportCompany.class);
        modelMock = mock(AircraftModel.class);
        engineMock = mock(EngineModel.class);
        countryMock = mock(Country.class);

        when(modelMock.compatibleEngines()).thenReturn(List.of(engineMock));

        when(modelMock.maxPassengerCapacity()).thenReturn(300);
    }
    @Test
    public void ensureFactoryBuildsAircraftCorrectly() {
        // Arrange
        AircraftFactory factory = new AircraftFactory();
        String registrationStr = "CS-TPA";
        LocalDate mfgDate = LocalDate.now().minusYears(1);

        // Act
        Aircraft aircraft = factory.withData(registrationStr, 10, 20, 150, mfgDate)
                .linkedTo(companyMock, modelMock, engineMock, countryMock)
                .build();

        // Assert
        assertNotNull(aircraft, "The factory should have built the aircraft successfully.");

        assertEquals(registrationStr, aircraft.identity().registrationNumber());
        assertEquals(180, aircraft.cabinConfiguration().totalSeats());
        assertEquals("ACTIVE", aircraft.operationalStatus().status());
    }

    @Test
    public void ensureFactoryRejectsMissingData() {
        // Arrange
        AircraftFactory factory = new AircraftFactory();

        // Act & Assert - We attempt to call build() without invoking the data injection methods
        assertThrows(IllegalStateException.class, factory::build,
                "The factory must reject construction if required data is missing.");
    }
}