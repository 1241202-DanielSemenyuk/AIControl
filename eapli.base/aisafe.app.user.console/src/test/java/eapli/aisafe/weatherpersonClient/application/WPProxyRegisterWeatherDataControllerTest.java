package eapli.aisafe.weatherpersonClient.application;

import eapli.aisafe.app.user.weatherpersonClientApp.application.RegisterWeatherDataController;
import eapli.aisafe.app.user.weatherpersonClientApp.tcp.WPClient;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class WPProxyRegisterWeatherDataControllerTest {

    private WPClient client;
    private RegisterWeatherDataController controller;

    @Before
    public void setUp() {
        client = mock(WPClient.class);
        controller = new RegisterWeatherDataController(client);
    }

    @Test
    public void ensureRegistrationSendsWeatherDataToServer() throws IOException {
        when(client.receive()).thenReturn("SUCCESS: Weather data registered.");

        final String response = controller.registerWeatherData(
                12.5, 90.0, LocalDate.of(2026, 1, 1), 7L,
                41.0, -9.0, 42.0, -8.0);

        assertEquals("SUCCESS: Weather data registered.", response);
        verify(client).send(
                "REGISTER_WEATHER_DATA,12.5,90.0,2026-01-01,7,41.0,-9.0,42.0,-8.0");
    }

    @Test
    public void ensureRegistrationConnectionFailureReturnsError() throws IOException {
        doThrow(new IOException("Broken pipe")).when(client).send(
                "REGISTER_WEATHER_DATA,12.5,90.0,2026-01-01,7,41.0,-9.0,42.0,-8.0");

        final String response = controller.registerWeatherData(
                12.5, 90.0, LocalDate.of(2026, 1, 1), 7L,
                41.0, -9.0, 42.0, -8.0);

        assertTrue(response.startsWith("ERROR:"));
    }
}
