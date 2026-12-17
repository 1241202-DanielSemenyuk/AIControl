package eapli.aisafe.consultweatherdata.dto;

import java.time.LocalDate;

public class WeatherDataDTO {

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
}
