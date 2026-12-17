package eapli.aisafe.weatherpersonClient.application;

import eapli.aisafe.app.user.weatherpersonClientApp.application.AuthController;
import eapli.aisafe.app.user.weatherpersonClientApp.tcp.WPClient;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class WPProxyAuthControllerTest {

    private WPClient client;
    private AuthController controller;

    @Before
    public void setUp() {
        client = mock(WPClient.class);
        controller = new AuthController(client);
    }

    @Test
    public void ensureAuthenticationSendsCredentialsToServer() throws IOException {
        when(client.receive()).thenReturn("SUCCESS: Authenticated as weather.person");

        final boolean authenticated = controller.authenticate("weather.person", "Password1");

        assertTrue(authenticated);
        verify(client).send("WEATHER_PERSON_AUTH,weather.person,Password1");
    }

    @Test
    public void ensureAuthenticationFailureReturnsFalse() throws IOException {
        when(client.receive()).thenReturn("ERROR: Authentication failed");

        assertFalse(controller.authenticate("weather.person", "wrong"));
    }

    @Test
    public void ensureConnectionFailureReturnsFalse() throws IOException {
        doThrow(new IOException("Connection reset"))
                .when(client).send("WEATHER_PERSON_AUTH,weather.person,Password1");

        assertFalse(controller.authenticate("weather.person", "Password1"));
    }

    @Test
    public void ensureMissingCredentialsAreRejectedLocally() {
        assertFalse(controller.authenticate(" ", "Password1"));
        assertFalse(controller.authenticate("weather.person", ""));
    }
}
