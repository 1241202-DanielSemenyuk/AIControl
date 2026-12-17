package eapli.aisafe.importbulkweatherdata.dto;

import java.time.LocalDate;

public class WeatherDataRecordDTO {
    public final LocalDate date;
    public final double windSpeed;
    public final double windDir;
    public final Long areaCode;
    public final double acaTopLeftLat;
    public final double acaTopLeftLon;
    public final double acaBottomRightLat;
    public final double acaBottomRightLon;
    public final double lat1;
    public final double lon1;
    public final double lat2;
    public final double lon2;

    public WeatherDataRecordDTO(final LocalDate date, final double windSpeed, final double windDir,
                                final Long areaCode,
                                final double acaTopLeftLat, final double acaTopLeftLon,
                                final double acaBottomRightLat, final double acaBottomRightLon,
                                final double lat1, final double lon1,
                                final double lat2, final double lon2) {
        this.date = date;
        this.windSpeed = windSpeed;
        this.windDir = windDir;
        this.areaCode = areaCode;
        this.acaTopLeftLat = acaTopLeftLat;
        this.acaTopLeftLon = acaTopLeftLon;
        this.acaBottomRightLat = acaBottomRightLat;
        this.acaBottomRightLon = acaBottomRightLon;
        this.lat1 = lat1;
        this.lon1 = lon1;
        this.lat2 = lat2;
        this.lon2 = lon2;
    }
}


