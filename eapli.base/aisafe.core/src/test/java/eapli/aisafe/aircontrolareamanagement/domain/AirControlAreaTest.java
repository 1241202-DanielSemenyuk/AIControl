package eapli.aisafe.aircontrolareamanagement.domain;

import eapli.aisafe.airportmanagement.domain.Coordinates;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.*;

public class AirControlAreaTest {

    @Test
    public void ensureAirControlAreaCanBeCreated() {
        AirControlArea aca = new AirControlArea(validBoundaries());

        assertNotNull(aca);
        assertEquals(validBoundaries(), aca.boundaries());
    }

    @Test
    public void ensureAirControlAreaContainsPointInside() {
        AirControlArea aca = new AirControlArea(validBoundaries());

        assertTrue(aca.contains(new Coordinates(15, 15, 150)));
    }

    @Test
    public void ensureAirControlAreaContainsBoundaryPoint() {
        AirControlArea aca = new AirControlArea(validBoundaries());

        assertTrue(aca.contains(new Coordinates(10, 10, 100)));
        assertTrue(aca.contains(new Coordinates(20, 20, 100)));
    }

    @Test
    public void ensureAirControlAreaDoesNotContainPointOutside() {
        AirControlArea aca = new AirControlArea(validBoundaries());

        assertFalse(aca.contains(new Coordinates(25, 25, 100)));
    }

    @Test
    public void ensureAirControlAreaSameAsDependsOnIdentity() {
        AirControlArea subject = new AirControlArea(validBoundaries()) {
            @Override
            public Long identity() {
                return 42L;
            }
        };

        AirControlArea sameIdentity = new AirControlArea(validBoundaries()) {
            @Override
            public Long identity() {
                return 42L;
            }
        };

        AirControlArea differentIdentity = new AirControlArea(validBoundaries()) {
            @Override
            public Long identity() {
                return 43L;
            }
        };

        assertTrue(subject.sameAs(sameIdentity));
        assertFalse(subject.sameAs(differentIdentity));
    }

    private Boundaries validBoundaries() {
        return new Boundaries(Arrays.asList(
                new Coordinates(10, 10, 100),
                new Coordinates(10, 20, 100),
                new Coordinates(20, 20, 100),
                new Coordinates(20, 10, 100)
        ));
    }
}
