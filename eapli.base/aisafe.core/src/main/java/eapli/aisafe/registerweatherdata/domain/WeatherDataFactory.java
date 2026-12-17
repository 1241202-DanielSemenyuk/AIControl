package eapli.aisafe.registerweatherdata.domain;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;
import eapli.aisafe.airportmanagement.domain.Coordinates;
import eapli.framework.domain.model.DomainFactory;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class WeatherDataFactory implements DomainFactory<WeatherData> {

    private final LocalDate date;
    private final double windSpeed;
    private final double windDir;
    private final AirControlArea airControlArea;
    private final double lat1;
    private final double lon1;
    private final double lat2;
    private final double lon2;

    public WeatherDataFactory(LocalDate date, double windSpeed, double windDir,
                              AirControlArea airControlArea,double lat1,double lon1,
                              double lat2,double lon2) {
        this.date = date;
        this.windSpeed = windSpeed;
        this.windDir = windDir;
        this.airControlArea = airControlArea;
        this.lat1 = lat1;
        this.lon1 = lon1;
        this.lat2 = lat2;
        this.lon2 = lon2;
    }

    @Override
    public WeatherData build() {

        Coordinates cord1 = new Coordinates(lat1,lon1,airControlArea.minElevation());
        Coordinates cord2 = new Coordinates(lat1,lon2,airControlArea.minElevation());
        Coordinates cord3 = new Coordinates(lat2,lon2,airControlArea.minElevation());
        Coordinates cord4 = new Coordinates(lat2,lon1,airControlArea.minElevation());
        List<Coordinates> coordinatesList = Arrays.asList(cord1, cord2, cord3, cord4);
        Boundaries boundaries = new Boundaries(coordinatesList);

        Date newDate = new  Date(date);

        WindSpeed newWindSpeed = new WindSpeed(windSpeed);

        WindDirection  newWindDir = new WindDirection(windDir);

        return new WeatherData(newDate, newWindSpeed, newWindDir, airControlArea, boundaries);
    }



}
