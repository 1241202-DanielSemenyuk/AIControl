package eapli.aisafe.app.user.pilotClientApp.application;

import eapli.aisafe.app.user.weatherpersonClientApp.DTO.WeatherDataDTO;
import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class PilotProxyInsertController {

    private final ATCClient client;

    public PilotProxyInsertController(final ATCClient client) {
        if (client == null) {
            throw new IllegalArgumentException("Client cannot be null.");
        }
        this.client = client;
    }

    public List<WeatherDataDTO> getWeatherDataForAcaAndFlightPlan(Long areaCode, Long flightPlanId) {
        try {
            client.send("GET_WEATHER_FOR_ACA_AND_FP," + areaCode + "," + flightPlanId);
            String response = client.receive();
            final List<WeatherDataDTO> records = new ArrayList<>();
            if (isErrorResponse(response)) {
                throw new IllegalStateException(response);
            }
            if (response.startsWith("SUCCESS:")) {
                String payload = response.substring("SUCCESS:".length());
                if (!payload.isEmpty() && !payload.equals("NONE")) {
                    String[] lines = payload.split(";");
                    for (String line : lines) {
                        if (!line.trim().isEmpty()) {
                            records.add(WeatherDataDTO.fromTCP(line));
                        }
                    }
                }
            }
            return records;
        } catch (final IOException e) {
            throw new IllegalStateException("Unable to fetch weather data remotely: " + e.getMessage(), e);
        }
    }

    public void addWeatherInformationToFlightPlan(String flightDesignator, Long flightPlanId, Set<Long> weatherDataIds) {
        try {
            StringBuilder command = new StringBuilder("ADD_WEATHER_INFO,").append(flightDesignator).append(",").append(flightPlanId);
            for (Long id : weatherDataIds) {
                command.append(",").append(id);
            }
            client.send(command.toString());
            String response = client.receive();
            if (isErrorResponse(response) || !response.startsWith("SUCCESS:")) {
                throw new IllegalStateException(response);
            }
        } catch (final IOException e) {
            throw new IllegalStateException("Unable to add weather info remotely: " + e.getMessage(), e);
        }
    }

    private boolean isErrorResponse(final String response) {
        return response.startsWith("ERROR:")
                || response.startsWith("BAD_REQUEST:")
                || response.startsWith("BAD_REQUEST,")
                || response.startsWith("SERVER_ERROR:");
    }
}
