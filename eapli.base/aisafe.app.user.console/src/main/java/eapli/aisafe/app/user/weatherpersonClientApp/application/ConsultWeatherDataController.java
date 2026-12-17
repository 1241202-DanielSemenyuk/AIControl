package eapli.aisafe.app.user.weatherpersonClientApp.application;

import eapli.aisafe.app.user.weatherpersonClientApp.DTO.AirControlAreaDTO;
import eapli.aisafe.app.user.weatherpersonClientApp.DTO.WeatherDataDTO;
import eapli.aisafe.app.user.weatherpersonClientApp.tcp.WPClient;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ConsultWeatherDataController {

    private static final String LIST_START = "WEATHER_DATA_LIST_START";
    private static final String LIST_END = "WEATHER_DATA_LIST_END";
    private static final String AREA_LIST_START = "AIR_CONTROL_AREA_LIST_START";
    private static final String AREA_LIST_END = "AIR_CONTROL_AREA_LIST_END";

    private final WPClient client;

    public ConsultWeatherDataController(final WPClient client) {
        if (client == null) {
            throw new IllegalArgumentException("Client cannot be null.");
        }
        this.client = client;
    }

    public List<AirControlAreaDTO> getAirControlAreas() {
        try {
            client.send("LIST_AIR_CONTROL_AREAS");
            final List<String> responseLines = client.receiveList(AREA_LIST_START, AREA_LIST_END);
            final List<AirControlAreaDTO> areas = new ArrayList<>();
            for (final String line : responseLines) {
                if (isErrorResponse(line)) {
                    throw new IllegalStateException(line);
                }
                areas.add(AirControlAreaDTO.fromTCP(line));
            }
            return areas;
        } catch (final IOException e) {
            throw new IllegalStateException("Unable to list air control areas: " + e.getMessage(), e);
        }
    }

    public List<WeatherDataDTO> consultWeatherData(final LocalDate day, final Long areaCode) {
        if (day == null || areaCode == null) {
            throw new IllegalArgumentException("Date and ACA code are required.");
        }

        try {
            client.send("LIST_WEATHER_DATA," + day + "," + areaCode);
            final List<String> responseLines = client.receiveList(LIST_START, LIST_END);
            final List<WeatherDataDTO> records = new ArrayList<>();
            for (final String line : responseLines) {
                if (isErrorResponse(line)) {
                    throw new IllegalStateException(line);
                }
                records.add(WeatherDataDTO.fromTCP(line));
            }
            return records;
        } catch (final IOException e) {
            throw new IllegalStateException("Unable to consult weather data: " + e.getMessage(), e);
        }
    }

    private boolean isErrorResponse(final String response) {
        return response.startsWith("ERROR:")
                || response.startsWith("BAD_REQUEST:")
                || response.startsWith("BAD_REQUEST,")
                || response.startsWith("SERVER_ERROR:");
    }
}
