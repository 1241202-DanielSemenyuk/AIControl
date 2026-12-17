package eapli.aisafe.app.user.weatherpersonClientApp.DTO;

import java.time.LocalDate;

public class WeatherDataDTO {

    private static final int FIELD_COUNT = 11;

    public final Long weatherDataId;
    public final LocalDate day;
    public final Long areaCode;
    public final double windSpeed;
    public final double windDirection;
    public final double minLatitude;
    public final double maxLatitude;
    public final double minLongitude;
    public final double maxLongitude;
    public final double minElevation;
    public final double maxElevation;

    public WeatherDataDTO(final Long weatherDataId, final LocalDate day, final Long areaCode,
                          final double windSpeed, final double windDirection,
                          final double minLatitude, final double maxLatitude,
                          final double minLongitude, final double maxLongitude,
                          final double minElevation, final double maxElevation) {
        this.weatherDataId = weatherDataId;
        this.day = day;
        this.areaCode = areaCode;
        this.windSpeed = windSpeed;
        this.windDirection = windDirection;
        this.minLatitude = minLatitude;
        this.maxLatitude = maxLatitude;
        this.minLongitude = minLongitude;
        this.maxLongitude = maxLongitude;
        this.minElevation = minElevation;
        this.maxElevation = maxElevation;
    }

    public static WeatherDataDTO fromTCP(final String line) {
        if (line == null) {
            throw new IllegalArgumentException("Weather data response line cannot be null.");
        }

        final String[] fields = line.split(",", -1);
        if (fields.length != FIELD_COUNT) {
            throw new IllegalArgumentException("Invalid weather data response: expected 11 fields.");
        }

        try {
            return new WeatherDataDTO(
                    Long.valueOf(fields[0]),
                    LocalDate.parse(fields[1]),
                    Long.valueOf(fields[2]),
                    Double.parseDouble(fields[3]),
                    Double.parseDouble(fields[4]),
                    Double.parseDouble(fields[5]),
                    Double.parseDouble(fields[6]),
                    Double.parseDouble(fields[7]),
                    Double.parseDouble(fields[8]),
                    Double.parseDouble(fields[9]),
                    Double.parseDouble(fields[10]));
        } catch (final RuntimeException e) {
            throw new IllegalArgumentException("Invalid weather data response values.", e);
        }
    }
}
