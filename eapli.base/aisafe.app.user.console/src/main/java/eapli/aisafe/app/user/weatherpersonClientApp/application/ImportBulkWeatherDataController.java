package eapli.aisafe.app.user.weatherpersonClientApp.application;

import eapli.aisafe.app.user.weatherpersonClientApp.tcp.WPClient;

import java.io.IOException;
import java.nio.file.Path;

public class ImportBulkWeatherDataController {

    private final WPClient client;

    public ImportBulkWeatherDataController(final WPClient client) {
        if (client == null) {
            throw new IllegalArgumentException("Client cannot be null.");
        }
        this.client = client;
    }

    public String importWeatherData(final String filePath) {
        if (filePath == null || filePath.isBlank()) {
            return "ERROR: Weather data file path cannot be empty.";
        }

        try {
            final String response = client.importBulkWeatherData(Path.of(filePath.trim()));
            return response == null ? "ERROR: Empty response from server." : response;
        } catch (final IOException | IllegalArgumentException e) {
            return "ERROR: " + e.getMessage();
        }
    }
}
