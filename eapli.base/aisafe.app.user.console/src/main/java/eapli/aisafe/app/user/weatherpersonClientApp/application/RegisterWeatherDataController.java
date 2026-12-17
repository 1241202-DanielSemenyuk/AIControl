package eapli.aisafe.app.user.weatherpersonClientApp.application;

import eapli.aisafe.app.user.weatherpersonClientApp.tcp.WPClient;

import java.io.IOException;
import java.time.LocalDate;

public class RegisterWeatherDataController {

    private final WPClient client;

    public RegisterWeatherDataController(final WPClient client) {
        if (client == null) {
            throw new IllegalArgumentException("Client cannot be null.");
        }
        this.client = client;
    }

    public String registerWeatherData(final double windSpeed, final double windDirection,
                                      final LocalDate date, final Long areaCode,
                                      final double lat1, final double lon1,
                                      final double lat2, final double lon2) {
        if (date == null || areaCode == null) {
            throw new IllegalArgumentException("Date and ACA code are required.");
        }

        final String command = "REGISTER_WEATHER_DATA,"
                + windSpeed + "," + windDirection + "," + date + "," + areaCode + ","
                + lat1 + "," + lon1 + "," + lat2 + "," + lon2;

        try {
            client.send(command);
            final String response = client.receive();
            return response == null ? "ERROR: Empty response from server." : response;
        } catch (final IOException e) {
            return "ERROR: " + e.getMessage();
        }
    }
}
