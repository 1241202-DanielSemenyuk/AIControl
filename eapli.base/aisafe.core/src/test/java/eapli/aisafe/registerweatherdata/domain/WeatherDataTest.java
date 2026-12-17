package eapli.aisafe.registerweatherdata.domain;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;
import eapli.aisafe.airportmanagement.domain.Coordinates;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.*;

public class WeatherDataTest {

    private Boundaries buildBoundaries() {
        return new Boundaries(Arrays.asList(
                new Coordinates(0.0, 0.0, 1.0),
                new Coordinates(0.0, 1.0, 1.0),
                new Coordinates(1.0, 1.0, 1.0),
                new Coordinates(1.0, 0.0, 1.0)
        ));
    }

    private AirControlArea buildArea() {
        return new AirControlArea(buildBoundaries());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeInstantiatedWithNullDate() {
        new WeatherData(null, new WindSpeed(1), new WindDirection(10), buildArea(), buildBoundaries());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeInstantiatedWithNullWindDirection() {
        new WeatherData(new Date("01/01/2020"), new WindSpeed(1), null, buildArea(), buildBoundaries());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeInstantiatedWithNullWindSpeed() {
        new WeatherData(new Date("01/01/2020"), null, new WindDirection(10), buildArea(), buildBoundaries());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureWeatherDataCannotBeCreatedWithoutAirControlArea() {
        new WeatherData(new Date("01/01/2020"), new WindSpeed(1), new WindDirection(10), null, buildBoundaries());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureWeatherDataCannotBeCreatedWithoutBoundaries() {
        new WeatherData(new Date("01/01/2020"), new WindSpeed(1), new WindDirection(10), buildArea(), null);
    }

    @Test
    public void ensureWeatherDataIsCreatedWithValidParameters() {
        WeatherData wd = new WeatherData(new Date("01/01/2020"), new WindSpeed(1), new WindDirection(10), buildArea(), buildBoundaries());
        assertNotNull(wd);
    }
}

