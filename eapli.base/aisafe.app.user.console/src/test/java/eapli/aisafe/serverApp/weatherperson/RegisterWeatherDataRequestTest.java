package eapli.aisafe.serverApp.weatherperson;

import eapli.aisafe.app.user.server.weatherperson.RegisterWeatherDataRequest;
import eapli.aisafe.registerweatherdata.DTO.AirControlAreaDTO;
import eapli.aisafe.registerweatherdata.application.RegisterWeatherDataController;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class RegisterWeatherDataRequestTest {

    @Test
    public void ensureMissingArgumentsReturnBadRequest() {
        final String response = new RegisterWeatherDataRequest(
                "REGISTER_WEATHER_DATA", new String[]{"10", "90"}).execute();

        assertTrue(response.startsWith("BAD_REQUEST:"));
    }

    @Test
    public void ensureInvalidNumericArgumentReturnsBadRequest() {
        final String response = new RegisterWeatherDataRequest(
                "REGISTER_WEATHER_DATA,fast,90,2026-01-01,1,0,0,1,1",
                new String[]{"fast", "90", "2026-01-01", "1", "0", "0", "1", "1"}).execute();

        assertTrue(response.startsWith("BAD_REQUEST:"));
        assertTrue(response.contains("wind speed must be a valid number"));
    }

    @Test
    public void ensureValidArgumentsRegisterWeatherData() {
        final RegisterWeatherDataController controller = mock(RegisterWeatherDataController.class);
        when(controller.registerWeatherData(
                eq(12.5), eq(90.0), eq(LocalDate.of(2026, 1, 1)),
                any(AirControlAreaDTO.class), eq(41.0), eq(-9.0), eq(42.0), eq(-8.0)))
                .thenReturn(true);

        final RegisterWeatherDataRequest request = new RegisterWeatherDataRequest(
                "REGISTER_WEATHER_DATA,12.5,90,2026-01-01,7,41,-9,42,-8",
                new String[]{"12.5", "90", "2026-01-01", "7", "41", "-9", "42", "-8"});
        request.setController(controller);

        final String response = request.execute();

        assertEquals("SUCCESS: Weather data registered.", response);
        final ArgumentCaptor<AirControlAreaDTO> areaCaptor = ArgumentCaptor.forClass(AirControlAreaDTO.class);
        verify(controller).registerWeatherData(
                eq(12.5), eq(90.0), eq(LocalDate.of(2026, 1, 1)),
                areaCaptor.capture(), eq(41.0), eq(-9.0), eq(42.0), eq(-8.0));
        assertEquals(Long.valueOf(7), areaCaptor.getValue().areaCode);
    }
}
