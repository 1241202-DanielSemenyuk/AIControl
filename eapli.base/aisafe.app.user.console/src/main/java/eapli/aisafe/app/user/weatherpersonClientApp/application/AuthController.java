package eapli.aisafe.app.user.weatherpersonClientApp.application;

import eapli.aisafe.app.user.weatherpersonClientApp.tcp.WPClient;

import java.io.IOException;

public class AuthController {

    private final WPClient client;

    public AuthController(final WPClient client) {
        if (client == null) {
            throw new IllegalArgumentException("Client cannot be null.");
        }
        this.client = client;
    }

    public boolean authenticate(final String username, final String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return false;
        }

        try {
            client.send("WEATHER_PERSON_AUTH," + username.trim() + "," + password);
            final String response = client.receive();
            return response != null && response.startsWith("SUCCESS:");
        } catch (final IOException | IllegalArgumentException e) {
            return false;
        }
    }
}
