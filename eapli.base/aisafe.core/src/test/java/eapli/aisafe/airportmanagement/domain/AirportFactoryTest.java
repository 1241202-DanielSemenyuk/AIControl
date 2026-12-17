package eapli.aisafe.airportmanagement.domain;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class AirportFactoryTest {

    @Test
    public void ensureFactoryBuildsAirportWhenAllDataIsValid() {
        final AirControlArea aca = validAca();
        final Long countryId = 1L;

        final Airport subject = new AirportFactory()
                .withData(
                        "Francisco Sa Carneiro",
                        "OPO",
                        "LPPR",
                        41.248,
                        -8.681,
                        69.0,
                        "Porto",
                        countryId
                )
                .linkedTo(aca)
                .build();

        assertNotNull(subject);
        assertEquals("OPO", subject.iata().code());
        assertEquals("LPPR", subject.icao().code());
        assertEquals(countryId, subject.town().countryId());
    }

    @Test(expected = IllegalStateException.class)
    public void ensureBuildFailsWhenAirControlAreaWasNotLinked() {
        new AirportFactory()
                .withData(
                        "Francisco Sa Carneiro",
                        "OPO",
                        "LPPR",
                        41.248,
                        -8.681,
                        69.0,
                        "Porto",
                        1L
                )
                .build();
    }

    private static AirControlArea validAca() {
        return new AirControlArea(new Boundaries(Arrays.asList(
                new Coordinates(40.0, -9.0, 1),
                new Coordinates(40.0, -8.0, 1),
                new Coordinates(42.0, -8.0, 1),
                new Coordinates(42.0, -9.0, 1)
        )));
    }
}
