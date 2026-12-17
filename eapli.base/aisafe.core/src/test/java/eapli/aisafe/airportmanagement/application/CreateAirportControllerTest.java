package eapli.aisafe.airportmanagement.application;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.airportmanagement.domain.Airport;
import eapli.aisafe.airportmanagement.domain.IATAAirportCode;
import eapli.aisafe.airportmanagement.domain.ICAOAirportCode;
import eapli.aisafe.airportmanagement.repositories.AirportRepository;
import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.countrymanagement.repositories.CountryRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class CreateAirportControllerTest {

    private AuthorizationService authz;
    private AirportRepository airportRepo;
    private AirControlAreaRepository acaRepo;
    private CountryRepository countryRepo;
    private CreateAirportController controller;

    @Before
    public void setUp() {
        authz = mock(AuthorizationService.class);
        airportRepo = mock(AirportRepository.class);
        acaRepo = mock(AirControlAreaRepository.class);
        countryRepo = mock(CountryRepository.class);

        controller = new CreateAirportController(authz, airportRepo, acaRepo, countryRepo);
    }

    @Test
    public void ensureAirportIsCreatedAndSavedSuccessfully() {
        when(acaRepo.ofIdentity(1L)).thenReturn(Optional.of(new AirControlArea()));
        when(countryRepo.ofIdentity(1L)).thenReturn(Optional.of(mock(Country.class)));
        when(airportRepo.findByIata(any(IATAAirportCode.class))).thenReturn(Optional.empty());
        when(airportRepo.findByIcao(any(ICAOAirportCode.class))).thenReturn(Optional.empty());
        when(airportRepo.save(any(Airport.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final String name = "Francisco Sa Carneiro";
        final String iata = "OPO";
        final String icao = "LPPR";
        final double lat = 41.248;
        final double lon = -8.681;
        final double elev = 69.0;
        final String town = "Porto";
        final Long countryId = 1L;
        final Long acaId = 1L;

        Airport result = controller.createAirport(name, iata, icao, lat, lon, elev, town, countryId, acaId);

        assertNotNull(result);
        assertEquals("OPO", result.iata().code());
        assertEquals(Long.valueOf(1L), result.town().countryId());
        verify(airportRepo).save(any(Airport.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotCreateAirportWithNonExistentACA() {
        when(acaRepo.ofIdentity(999L)).thenReturn(Optional.empty());

        final Long invalidAcaId = 999L;
        controller.createAirport("Humberto Delgado", "LIS", "LPPT", 38.774, -9.134, 114.0, "Lisboa", 1L, invalidAcaId);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotCreateIfIataAlreadyExists() {
        when(acaRepo.ofIdentity(1L)).thenReturn(Optional.of(new AirControlArea()));
        when(countryRepo.ofIdentity(1L)).thenReturn(Optional.of(mock(Country.class)));
        when(airportRepo.findByIata(any(IATAAirportCode.class)))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(mock(Airport.class)));
        when(airportRepo.findByIcao(any(ICAOAirportCode.class))).thenReturn(Optional.empty());
        when(airportRepo.save(any(Airport.class))).thenAnswer(invocation -> invocation.getArgument(0));

        controller.createAirport("Aeroporto 1", "OPO", "LPPR", 41.248, -8.681, 69.0, "Porto", 1L, 1L);
        controller.createAirport("Aeroporto 2", "OPO", "LPZZ", 40.0, -8.0, 10.0, "Coimbra", 1L, 1L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotCreateIfIcaoAlreadyExists() {
        when(acaRepo.ofIdentity(1L)).thenReturn(Optional.of(new AirControlArea()));
        when(countryRepo.ofIdentity(1L)).thenReturn(Optional.of(mock(Country.class)));
        when(airportRepo.findByIata(any(IATAAirportCode.class))).thenReturn(Optional.empty());
        when(airportRepo.findByIcao(any(ICAOAirportCode.class)))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(mock(Airport.class)));
        when(airportRepo.save(any(Airport.class))).thenAnswer(invocation -> invocation.getArgument(0));

        controller.createAirport("Aeroporto 1", "OPO", "LPPR", 41.248, -8.681, 69.0, "Porto", 1L, 1L);
        controller.createAirport("Aeroporto 3", "LIS", "LPPR", 38.774, -9.134, 114.0, "Lisboa", 1L, 1L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotCreateAirportWithNonExistentCountryId() {
        when(acaRepo.ofIdentity(1L)).thenReturn(Optional.of(new AirControlArea()));
        when(airportRepo.findByIata(any(IATAAirportCode.class))).thenReturn(Optional.empty());
        when(airportRepo.findByIcao(any(ICAOAirportCode.class))).thenReturn(Optional.empty());
        when(countryRepo.ofIdentity(eq(999L))).thenReturn(Optional.empty());

        controller.createAirport("Aeroporto 1", "OPO", "LPPR", 41.248, -8.681, 69.0, "Porto", 999L, 1L);
    }
}