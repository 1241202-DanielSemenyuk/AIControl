package eapli.aisafe.weatherpersonClient.application;

import eapli.aisafe.app.user.weatherpersonClientApp.DTO.AirControlAreaDTO;
import eapli.aisafe.app.user.weatherpersonClientApp.DTO.WeatherDataDTO;
import eapli.aisafe.app.user.weatherpersonClientApp.application.ConsultWeatherDataController;
import eapli.aisafe.app.user.weatherpersonClientApp.tcp.WPClient;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ConsultWeatherDataControllerTest {

    private WPClient client;
    private ConsultWeatherDataController controller;

    @Before
    public void setUp() {
        client = mock(WPClient.class);
        controller = new ConsultWeatherDataController(client);
    }

    @Test
    public void ensureAirControlAreasAreRequestedFromServer() throws IOException {
        when(client.receiveList("AIR_CONTROL_AREA_LIST_START", "AIR_CONTROL_AREA_LIST_END"))
                .thenReturn(List.of("7,Porto Control Area", "8,Lisbon Control Area"));

        final List<AirControlAreaDTO> areas = controller.getAirControlAreas();

        verify(client).send("LIST_AIR_CONTROL_AREAS");
        assertEquals(2, areas.size());
        assertEquals(Long.valueOf(7), areas.getFirst().areaCode);
        assertEquals("Porto Control Area", areas.getFirst().name);
    }

    @Test
    public void ensureAirControlAreaServerErrorIsNotParsed() throws IOException {
        when(client.receiveList("AIR_CONTROL_AREA_LIST_START", "AIR_CONTROL_AREA_LIST_END"))
                .thenReturn(List.of("SERVER_ERROR: unavailable"));

        assertThrows(IllegalStateException.class, () -> controller.getAirControlAreas());
    }

    @Test
    public void ensureConsultationReturnsTypedWeatherData() throws IOException {
        when(client.receiveList("WEATHER_DATA_LIST_START", "WEATHER_DATA_LIST_END"))
                .thenReturn(List.of(
                        "3,2026-01-01,7,12.5,90.0,41.0,42.0,-9.0,-8.0,100.0,1000.0"));

        final List<WeatherDataDTO> records = controller.consultWeatherData(
                LocalDate.of(2026, 1, 1), 7L);

        verify(client).send("LIST_WEATHER_DATA,2026-01-01,7");
        assertEquals(1, records.size());
        assertEquals(Long.valueOf(3), records.getFirst().weatherDataId);
        assertEquals(12.5, records.getFirst().windSpeed, 0.001);
    }

    @Test
    public void ensureServerErrorIsNotParsedAsWeatherData() throws IOException {
        when(client.receiveList("WEATHER_DATA_LIST_START", "WEATHER_DATA_LIST_END"))
                .thenReturn(List.of("BAD_REQUEST: invalid date"));

        assertThrows(IllegalStateException.class,
                () -> controller.consultWeatherData(LocalDate.of(2026, 1, 1), 7L));
    }

    @Test
    public void ensureConsultationConnectionFailureIsReported() throws IOException {
        doThrow(new IOException("Connection reset"))
                .when(client).send("LIST_WEATHER_DATA,2026-01-01,7");

        assertThrows(IllegalStateException.class,
                () -> controller.consultWeatherData(LocalDate.of(2026, 1, 1), 7L));
    }
}
