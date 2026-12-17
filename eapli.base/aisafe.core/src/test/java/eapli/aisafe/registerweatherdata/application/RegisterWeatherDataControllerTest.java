package eapli.aisafe.registerweatherdata.application;

import java.util.NoSuchElementException;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.airportmanagement.domain.Coordinates;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.registerweatherdata.DTO.AirControlAreaDTO;
import eapli.aisafe.registerweatherdata.domain.WeatherData;
import eapli.aisafe.registerweatherdata.repositories.WeatherDataRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import org.junit.Test;
import org.mockito.ArgumentMatchers;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

public class RegisterWeatherDataControllerTest {

    private static final double TOP_LEFT_LAT = 1.0;
    private static final double TOP_LEFT_LON = 0.0;
    private static final double BOTTOM_RIGHT_LAT = 0.0;
    private static final double BOTTOM_RIGHT_LON = 1.0;

    private AirControlArea buildACA() {
        Boundaries b = new Boundaries(Arrays.asList(
                new Coordinates(0.0, 0.0, 1.0),
                new Coordinates(0.0, 1.0, 1.0),
                new Coordinates(1.0, 1.0, 1.0),
                new Coordinates(1.0, 0.0, 1.0)
        ));
        return new AirControlArea(b);
    }

    @Test
    public void ensureCannotRegisterIfAirControlAreaDoesNotExist() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository acaRepo = mock(AirControlAreaRepository.class);
        final WeatherDataRepository wdRepo = mock(WeatherDataRepository.class);
        final TransactionalContext tx = mock(TransactionalContext.class);
        final RepositoryFactory repoFactory = mock(RepositoryFactory.class);

        when(repoFactory.newTransactionalContext()).thenReturn(tx);
        when(repoFactory.airControlAreas(tx)).thenReturn(acaRepo);
        when(repoFactory.weatherData(tx)).thenReturn(wdRepo);
        when(acaRepo.ofIdentity(1L)).thenReturn(Optional.empty());

        final RegisterWeatherDataController subject = new RegisterWeatherDataController(authz, repoFactory);
        final AirControlAreaDTO acaDTO = new AirControlAreaDTO(1L);
        final LocalDate date = LocalDate.now().minusDays(1);

        // Act & Assert
        try {
            subject.registerWeatherData(10.0, 45.0, date, acaDTO,
                    TOP_LEFT_LAT, TOP_LEFT_LON, BOTTOM_RIGHT_LAT, BOTTOM_RIGHT_LON);
            fail("Should throw NoSuchElementException");
        } catch (final NoSuchElementException e) {
            // Expected
            verify(tx).beginTransaction();
            verify(tx).rollback();
            verify(tx).close();
            verify(wdRepo, never()).save(any(WeatherData.class));
        }
    }

    @Test
    public void ensureCannotRegisterDuplicateDataForSameTimeAndArea() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository acaRepo = mock(AirControlAreaRepository.class);
        final WeatherDataRepository wdRepo = mock(WeatherDataRepository.class);
        final TransactionalContext tx = mock(TransactionalContext.class);
        final RepositoryFactory repoFactory = mock(RepositoryFactory.class);
        final AirControlArea aca = buildACA();

        when(repoFactory.newTransactionalContext()).thenReturn(tx);
        when(repoFactory.airControlAreas(tx)).thenReturn(acaRepo);
        when(repoFactory.weatherData(tx)).thenReturn(wdRepo);
        when(acaRepo.ofIdentity(1L)).thenReturn(Optional.of(aca));
        doThrow(new RuntimeException("Duplicate entry for same time and area"))
                .when(wdRepo).save(any(WeatherData.class));

        final RegisterWeatherDataController subject = new RegisterWeatherDataController(authz, repoFactory);
        final AirControlAreaDTO acaDTO = new AirControlAreaDTO(1L);
        final LocalDate date = LocalDate.now().minusDays(1);

        // Act & Assert
        try {
            subject.registerWeatherData(10.0, 45.0, date, acaDTO,
                    TOP_LEFT_LAT, TOP_LEFT_LON, BOTTOM_RIGHT_LAT, BOTTOM_RIGHT_LON);
            fail("Should throw RuntimeException for duplicate data");
        } catch (final RuntimeException e) {
            // Expected
            assertTrue("Should contain duplicate message", e.getMessage().contains("Duplicate"));
            verify(tx).beginTransaction();
            verify(tx).rollback();
            verify(tx).close();
            verify(wdRepo).save(any(WeatherData.class));
        }
    }

    @Test
    public void ensureControllerHandlesInvalidWindDirection() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository acaRepo = mock(AirControlAreaRepository.class);
        final WeatherDataRepository wdRepo = mock(WeatherDataRepository.class);
        final TransactionalContext tx = mock(TransactionalContext.class);
        final RepositoryFactory repoFactory = mock(RepositoryFactory.class);
        final AirControlArea aca = buildACA();

        when(repoFactory.newTransactionalContext()).thenReturn(tx);
        when(repoFactory.airControlAreas(tx)).thenReturn(acaRepo);
        when(repoFactory.weatherData(tx)).thenReturn(wdRepo);
        when(acaRepo.ofIdentity(1L)).thenReturn(Optional.of(aca));

        final RegisterWeatherDataController subject = new RegisterWeatherDataController(authz, repoFactory);
        final AirControlAreaDTO acaDTO = new AirControlAreaDTO(1L);
        final LocalDate date = LocalDate.now().minusDays(1);

        // Act & Assert - WindDirection > 360 should throw
        try {
            subject.registerWeatherData(10.0, 361.0, date, acaDTO,
                    TOP_LEFT_LAT, TOP_LEFT_LON, BOTTOM_RIGHT_LAT, BOTTOM_RIGHT_LON);
            fail("Should throw IllegalArgumentException for invalid wind direction");
        } catch (final IllegalArgumentException e) {
            // Expected
            verify(tx).beginTransaction();
            verify(tx).rollback();
            verify(tx).close();
            verify(wdRepo, never()).save(any(WeatherData.class));
        }
    }

    @Test
    public void ensureControllerHandlesInvalidWindSpeed() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository acaRepo = mock(AirControlAreaRepository.class);
        final WeatherDataRepository wdRepo = mock(WeatherDataRepository.class);
        final TransactionalContext tx = mock(TransactionalContext.class);
        final RepositoryFactory repoFactory = mock(RepositoryFactory.class);
        final AirControlArea aca = buildACA();

        when(repoFactory.newTransactionalContext()).thenReturn(tx);
        when(repoFactory.airControlAreas(tx)).thenReturn(acaRepo);
        when(repoFactory.weatherData(tx)).thenReturn(wdRepo);
        when(acaRepo.ofIdentity(1L)).thenReturn(Optional.of(aca));

        final RegisterWeatherDataController subject = new RegisterWeatherDataController(authz, repoFactory);
        final AirControlAreaDTO acaDTO = new AirControlAreaDTO(1L);
        final LocalDate date = LocalDate.now().minusDays(1);

        // Act & Assert - WindSpeed < 0 should throw
        try {
            subject.registerWeatherData(-5.0, 45.0, date, acaDTO,
                    TOP_LEFT_LAT, TOP_LEFT_LON, BOTTOM_RIGHT_LAT, BOTTOM_RIGHT_LON);
            fail("Should throw IllegalArgumentException for negative wind speed");
        } catch (final IllegalArgumentException e) {
            // Expected
            verify(tx).beginTransaction();
            verify(tx).rollback();
            verify(tx).close();
            verify(wdRepo, never()).save(any(WeatherData.class));
        }
    }

    @Test
    public void ensureWeatherDataIsSavedWhenValid() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository acaRepo = mock(AirControlAreaRepository.class);
        final WeatherDataRepository wdRepo = mock(WeatherDataRepository.class);
        final TransactionalContext tx = mock(TransactionalContext.class);
        final RepositoryFactory repoFactory = mock(RepositoryFactory.class);
        final AirControlArea aca = buildACA();

        when(repoFactory.newTransactionalContext()).thenReturn(tx);
        when(repoFactory.airControlAreas(tx)).thenReturn(acaRepo);
        when(repoFactory.weatherData(tx)).thenReturn(wdRepo);
        when(acaRepo.ofIdentity(1L)).thenReturn(Optional.of(aca));
        when(wdRepo.save(any(WeatherData.class))).thenReturn(new WeatherData());

        final RegisterWeatherDataController subject = new RegisterWeatherDataController(authz, repoFactory);
        final AirControlAreaDTO acaDTO = new AirControlAreaDTO(1L);
        final LocalDate date = LocalDate.now().minusDays(1);

        // Act
        final boolean result = subject.registerWeatherData(10.0, 45.0, date, acaDTO,
                TOP_LEFT_LAT, TOP_LEFT_LON, BOTTOM_RIGHT_LAT, BOTTOM_RIGHT_LON);

        // Assert
        assertTrue("Should return true on successful registration", result);
        verify(tx).beginTransaction();
        verify(tx).commit();
        verify(tx).close();
        verify(wdRepo).save(any(WeatherData.class));
    }
}

