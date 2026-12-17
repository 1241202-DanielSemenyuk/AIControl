package eapli.aisafe.weatherpersonClient.DTO;

import eapli.aisafe.app.user.weatherpersonClientApp.DTO.WeatherDataDTO;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class WeatherDataProxyDTOTest {

    @Test
    public void ensureProtocolLineIsMappedToDTO() {
        final WeatherDataDTO result = WeatherDataDTO.fromTCP(
                "3,2026-01-01,7,12.5,90.0,41.0,42.0,-9.0,-8.0,100.0,1000.0");

        assertEquals(Long.valueOf(3), result.weatherDataId);
        assertEquals(LocalDate.of(2026, 1, 1), result.day);
        assertEquals(Long.valueOf(7), result.areaCode);
        assertEquals(90.0, result.windDirection, 0.001);
    }

    @Test
    public void ensureMalformedProtocolLineIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> WeatherDataDTO.fromTCP("3,2026-01-01,7"));
        assertThrows(IllegalArgumentException.class,
                () -> WeatherDataDTO.fromTCP(
                        "id,2026-01-01,7,12.5,90.0,41.0,42.0,-9.0,-8.0,100.0,1000.0"));
    }
}
