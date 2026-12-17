package eapli.aisafe.flight.application;

import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.registerweatherdata.domain.WeatherData;
import eapli.aisafe.registerweatherdata.repositories.WeatherDataRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class InsertWeatherDataServiceTest {

    private RepositoryFactory repoFactoryMock;
    private TransactionalContext txMock;
    private FlightRepository flightRepoMock;
    private AirControlAreaRepository acaRepoMock;
    private WeatherDataRepository weatherDataRepoMock;

    private InsertWeatherDataService service;

    @Before
    public void setUp() {
        repoFactoryMock = mock(RepositoryFactory.class);
        txMock = mock(TransactionalContext.class);
        flightRepoMock = mock(FlightRepository.class);
        acaRepoMock = mock(AirControlAreaRepository.class);
        weatherDataRepoMock = mock(WeatherDataRepository.class);

        when(repoFactoryMock.newTransactionalContext()).thenReturn(txMock);
        when(repoFactoryMock.flights(txMock)).thenReturn(flightRepoMock);
        when(repoFactoryMock.airControlAreas(txMock)).thenReturn(acaRepoMock);
        when(repoFactoryMock.weatherData(txMock)).thenReturn(weatherDataRepoMock);

        service = new InsertWeatherDataService(repoFactoryMock);
    }

    @Test(expected = RuntimeException.class)
    public void testAddWeatherInformationToFlightPlan_FlightNotFound() {
        when(flightRepoMock.findByDesignator(any(FlightDesignator.class))).thenReturn(Optional.empty());

        service.addWeatherInformationToFlightPlan("TP123", 1L, Collections.singleton(1L));
    }

    @Test(expected = RuntimeException.class)
    public void testAddWeatherInformationToFlightPlan_WeatherDataNotFound() {
        Flight flightMock = mock(Flight.class);
        when(flightRepoMock.findByDesignator(any(FlightDesignator.class))).thenReturn(Optional.of(flightMock));
        when(weatherDataRepoMock.findByIds(any())).thenReturn(Collections.emptyList()); // None found

        service.addWeatherInformationToFlightPlan("TP123", 1L, Collections.singleton(1L));
    }

    @Test
    public void testAddWeatherInformationToFlightPlan_Success() {
        Flight flightMock = mock(Flight.class);
        WeatherData wdMock = mock(WeatherData.class);
        
        when(flightRepoMock.findByDesignator(any(FlightDesignator.class))).thenReturn(Optional.of(flightMock));
        when(weatherDataRepoMock.findByIds(any())).thenReturn(Collections.singletonList(wdMock));

        Set<Long> ids = new HashSet<>();
        ids.add(1L);

        service.addWeatherInformationToFlightPlan("TP123", 1L, ids);

        verify(txMock).beginTransaction();
        verify(flightMock).addWeatherInformation(eq(1L), anySet());
        verify(flightRepoMock).save(flightMock);
        verify(txMock).commit();
    }

    @Test(expected = RuntimeException.class)
    public void testAddWeatherInformationToFlightPlan_RollbacksOnException() {
        Flight flightMock = mock(Flight.class);
        WeatherData wdMock = mock(WeatherData.class);
        
        when(flightRepoMock.findByDesignator(any(FlightDesignator.class))).thenReturn(Optional.of(flightMock));
        when(weatherDataRepoMock.findByIds(any())).thenReturn(Collections.singletonList(wdMock));
        
        // Force an exception during save
        doThrow(new RuntimeException("DB Failure")).when(flightRepoMock).save(any());

        Set<Long> ids = new HashSet<>();
        ids.add(1L);

        try {
            service.addWeatherInformationToFlightPlan("TP123", 1L, ids);
        } finally {
            verify(txMock).beginTransaction();
            verify(txMock).rollback();
        }
    }

    @Test
    public void testGetDraftFlightPlans() {
        service.getDraftFlightPlans("TP123");
        verify(flightRepoMock).findDraftFlightPlansByDesignator(any(FlightDesignator.class));
    }

    @Test
    public void testGetAirControlAreas() {
        AirControlArea acaMock = mock(AirControlArea.class);
        when(acaMock.identity()).thenReturn(1L);
        when(acaRepoMock.findAll()).thenReturn(Collections.singletonList(acaMock));

        Iterable<eapli.aisafe.consultweatherdata.dto.AirControlAreaDTO> result = service.getAirControlAreas();
        
        verify(acaRepoMock).findAll();
        eapli.aisafe.consultweatherdata.dto.AirControlAreaDTO dto = result.iterator().next();
        org.junit.Assert.assertEquals("Air Control Area 1", dto.name);
    }

    @Test
    public void testGetWeatherDataForAcaAndFlightPlan() {
        service.getWeatherDataForAcaAndFlightPlan(1L, 2L);
        verify(weatherDataRepoMock).findAvailableWeatherDataForAcaAndFlightPlan(1L, 2L);
    }
}
