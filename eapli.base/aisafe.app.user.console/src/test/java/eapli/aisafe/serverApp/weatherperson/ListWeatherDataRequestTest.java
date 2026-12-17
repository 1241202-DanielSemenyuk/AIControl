package eapli.aisafe.serverApp.weatherperson;

import eapli.aisafe.app.user.server.weatherperson.ListWeatherDataRequest;
import eapli.aisafe.consultweatherdata.application.ConsultWeatherDataController;
import eapli.aisafe.consultweatherdata.dto.WeatherDataDTO;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ListWeatherDataRequestTest {

    @Test
    public void ensureMissingArgumentsReturnBadRequest() {
        final String response = new ListWeatherDataRequest(
                "LIST_WEATHER_DATA", new String[0]).execute();

        assertTrue(response.startsWith("BAD_REQUEST:"));
    }

    @Test
    public void ensureEmptyResultReturnsEmptyEnvelope() {
        final ConsultWeatherDataController controller = mock(ConsultWeatherDataController.class);
        when(controller.consultWeatherData(LocalDate.of(2026, 1, 1), 7L))
                .thenReturn(Collections.emptyList());

        final ListWeatherDataRequest request = new ListWeatherDataRequest(
                "LIST_WEATHER_DATA,2026-01-01,7", new String[]{"2026-01-01", "7"});
        request.setController(controller);

        final String response = request.execute();

        assertEquals("WEATHER_DATA_LIST_START\nWEATHER_DATA_LIST_END", response);
    }

    @Test
    public void ensureWeatherDataIsReturnedInsideEnvelope() {
        final ConsultWeatherDataController controller = mock(ConsultWeatherDataController.class);
        final WeatherDataDTO record = new WeatherDataDTO(
                3L, LocalDate.of(2026, 1, 1), 7L, 12.5, 90.0,
                41.0, 42.0, -9.0, -8.0, 100.0, 1000.0);
        when(controller.consultWeatherData(LocalDate.of(2026, 1, 1), 7L))
                .thenReturn(List.of(record));

        final ListWeatherDataRequest request = new ListWeatherDataRequest(
                "LIST_WEATHER_DATA,2026-01-01,7", new String[]{"2026-01-01", "7"});
        request.setController(controller);

        final String response = request.execute();

        assertEquals("WEATHER_DATA_LIST_START\n"
                + "3,2026-01-01,7,12.5,90.0,41.0,42.0,-9.0,-8.0,100.0,1000.0\n"
                + "WEATHER_DATA_LIST_END", response);
    }
}
