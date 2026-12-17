package eapli.aisafe.weatherpersonClient.DTO;

import eapli.aisafe.app.user.weatherpersonClientApp.DTO.AirControlAreaDTO;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class AirControlAreaDTOTest {

    @Test
    public void ensureProtocolLineIsParsed() {
        final AirControlAreaDTO area = AirControlAreaDTO.fromTCP(
                "7,Porto Control Area");

        assertEquals(Long.valueOf(7), area.areaCode);
        assertEquals("Porto Control Area", area.name);
    }

    @Test
    public void ensureInvalidProtocolLineIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> AirControlAreaDTO.fromTCP("invalid"));
    }
}
