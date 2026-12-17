package eapli.aisafe.consultweatherdata.application;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.airportmanagement.domain.Coordinates;
import eapli.aisafe.consultweatherdata.dto.AirControlAreaDTO;
import eapli.aisafe.consultweatherdata.dto.WeatherDataDTO;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.registerweatherdata.domain.Date;
import eapli.aisafe.registerweatherdata.domain.WeatherData;
import eapli.aisafe.registerweatherdata.domain.WindDirection;
import eapli.aisafe.registerweatherdata.domain.WindSpeed;
import eapli.aisafe.registerweatherdata.repositories.WeatherDataRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class ConsultWeatherDataControllerTest {

    private static final long ACA_ID = 43L;
    private static final LocalDate DAY = LocalDate.of(2026, 5, 25);

    @Test
    public void ensureWeatherPersonCanConsultWeatherDataForDayAndArea() {
        assertConsultSucceedsForAllowedActor();
    }

    @Test
    public void ensurePilotCanConsultWeatherDataForDayAndArea() {
        assertConsultSucceedsForAllowedActor();
    }

    @Test
    public void ensureFlightControlOperatorCanConsultWeatherDataForDayAndArea() {
        assertConsultSucceedsForAllowedActor();
    }

    @Test
    public void ensureAirControlAreasAreListedAsDTOsBeforeConsultingWeatherData() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final RepositoryFactory repoFactory = repositoryFactory(areaRepo, weatherRepo);
        final AirControlArea area = mock(AirControlArea.class);

        when(area.identity()).thenReturn(ACA_ID);
        when(areaRepo.findAll()).thenReturn(List.of(area));

        final ConsultWeatherDataController subject = new ConsultWeatherDataController(authz, repoFactory);

        // Act
        final List<AirControlAreaDTO> result = subject.getAirControlAreas();

        // Assert
        assertEquals(1, result.size());
        assertEquals("Air Control Area 43", result.getFirst().name);
        assertEquals(ACA_ID, result.getFirst().areaCode.longValue());
        verify(authz).ensureAuthenticatedUserHasAnyOf(
                AiSafeRoles.WEATHER_PERSON,
                AiSafeRoles.PILOT,
                AiSafeRoles.FLIGHT_CONTROL_OPERATOR,
                AiSafeRoles.ADMIN);
        verify(areaRepo).findAll();
        verifyNoInteractions(weatherRepo);
    }

    @Test
    public void ensureCannotConsultWithoutExistingAirControlArea() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final RepositoryFactory repoFactory = repositoryFactory(areaRepo, weatherRepo);

        when(areaRepo.ofIdentity(ACA_ID)).thenReturn(Optional.empty());

        final ConsultWeatherDataController subject = new ConsultWeatherDataController(authz, repoFactory);

        // Act & Assert
        try {
            subject.consultWeatherData(DAY, ACA_ID);
            fail("Should reject non-existing air control area");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("does not exist"));
            verify(weatherRepo, never()).findByDateAndAirControlArea(any(), any());
        }
    }

    @Test
    public void ensureEmptyListIsReturnedWhenNoWeatherDataExists() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final RepositoryFactory repoFactory = repositoryFactory(areaRepo, weatherRepo);
        final AirControlArea area = mock(AirControlArea.class);

        when(areaRepo.ofIdentity(ACA_ID)).thenReturn(Optional.of(area));
        when(weatherRepo.findByDateAndAirControlArea(DAY, ACA_ID)).thenReturn(Collections.emptyList());

        final ConsultWeatherDataController subject = new ConsultWeatherDataController(authz, repoFactory);

        // Act
        final List<WeatherDataDTO> result = subject.consultWeatherData(DAY, ACA_ID);

        // Assert
        assertTrue(result.isEmpty());
        verify(weatherRepo).findByDateAndAirControlArea(DAY, ACA_ID);
    }

    @Test
    public void ensureCannotConsultWithNullDay() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final RepositoryFactory repoFactory = repositoryFactory(areaRepo, weatherRepo);
        final ConsultWeatherDataController subject = new ConsultWeatherDataController(authz, repoFactory);

        // Act & Assert
        try {
            subject.consultWeatherData(null, ACA_ID);
            fail("Should reject null day");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("day"));
            verifyNoInteractions(areaRepo, weatherRepo);
        }
    }

    @Test
    public void ensureCannotConsultWithNullAreaCode() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final RepositoryFactory repoFactory = repositoryFactory(areaRepo, weatherRepo);
        final ConsultWeatherDataController subject = new ConsultWeatherDataController(authz, repoFactory);

        // Act & Assert
        try {
            subject.consultWeatherData(DAY, null);
            fail("Should reject null air control area code");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("area"));
            verifyNoInteractions(areaRepo, weatherRepo);
        }
    }

    private void assertConsultSucceedsForAllowedActor() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final RepositoryFactory repoFactory = repositoryFactory(areaRepo, weatherRepo);
        final AirControlArea area = mock(AirControlArea.class);
        final WeatherData weatherData = buildWeatherData(area);

        when(area.identity()).thenReturn(ACA_ID);
        when(areaRepo.ofIdentity(ACA_ID)).thenReturn(Optional.of(area));
        when(weatherRepo.findByDateAndAirControlArea(DAY, ACA_ID)).thenReturn(List.of(weatherData));

        final ConsultWeatherDataController subject = new ConsultWeatherDataController(authz, repoFactory);

        // Act
        final List<WeatherDataDTO> result = subject.consultWeatherData(DAY, ACA_ID);

        // Assert
        assertEquals(1, result.size());
        assertEquals(DAY, result.getFirst().day);
        assertEquals(ACA_ID, result.getFirst().areaCode.longValue());
        verify(authz).ensureAuthenticatedUserHasAnyOf(
                AiSafeRoles.WEATHER_PERSON,
                AiSafeRoles.PILOT,
                AiSafeRoles.FLIGHT_CONTROL_OPERATOR,
                AiSafeRoles.ADMIN);
        verify(areaRepo).ofIdentity(ACA_ID);
        verify(weatherRepo).findByDateAndAirControlArea(DAY, ACA_ID);
    }

    private RepositoryFactory repositoryFactory(final AirControlAreaRepository areaRepo,
                                                final WeatherDataRepository weatherRepo) {
        final RepositoryFactory repoFactory = mock(RepositoryFactory.class);
        when(repoFactory.airControlAreas()).thenReturn(areaRepo);
        when(repoFactory.weatherData()).thenReturn(weatherRepo);
        return repoFactory;
    }

    private WeatherData buildWeatherData(final AirControlArea area) {
        return new WeatherData(
                new Date(DAY),
                new WindSpeed(28.75),
                new WindDirection(90.0),
                area,
                buildBoundaries());
    }

    private Boundaries buildBoundaries() {
        return new Boundaries(Arrays.asList(
                new Coordinates(43.840454, -9.795711, 1.0),
                new Coordinates(43.840454, 4.936039, 1000.0),
                new Coordinates(37.052988, 4.936039, 1000.0),
                new Coordinates(37.052988, -9.795711, 1.0)
        ));
    }
}
