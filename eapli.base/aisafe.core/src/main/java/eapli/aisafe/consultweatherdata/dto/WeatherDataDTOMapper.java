package eapli.aisafe.consultweatherdata.dto;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;
import eapli.aisafe.registerweatherdata.domain.WeatherData;

import java.util.ArrayList;
import java.util.List;

public class WeatherDataDTOMapper {

    public WeatherDataDTO toDTO(final WeatherData weatherData) {
        if (weatherData == null) {
            throw new IllegalArgumentException("Weather data cannot be null");
        }

        final AirControlArea area = weatherData.airControlArea();
        final Boundaries boundaries = weatherData.boundaries();

        return new WeatherDataDTO(
                weatherData.identity(),
                weatherData.date().date(),
                area.identity(),
                weatherData.windSpeed().getWindSpeed(),
                weatherData.windDirection().getDirection(),
                boundaries.minLatitude(),
                boundaries.maxLatitude(),
                boundaries.minLongitude(),
                boundaries.maxLongitude(),
                boundaries.minElevation(),
                boundaries.maxElevation());
    }

    public List<WeatherDataDTO> toDTO(final Iterable<WeatherData> weatherData) {
        if (weatherData == null) {
            throw new IllegalArgumentException("Weather data list cannot be null");
        }

        final List<WeatherDataDTO> result = new ArrayList<>();
        for (final WeatherData record : weatherData) {
            result.add(toDTO(record));
        }
        return result;
    }
}
