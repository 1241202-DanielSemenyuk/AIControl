package eapli.aisafe.aircontrolareamanagement.domain;

import eapli.aisafe.airportmanagement.domain.Coordinates;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class BoundariesTest {

    @Test
    public void ensureBoundariesCanBeCreated() {
        List<Coordinates> coordinates = validCoordinates();

        Boundaries boundaries = new Boundaries(coordinates);

        assertNotNull(boundaries);
        assertEquals(coordinates, boundaries.obtainCoordinateList());
        assertEquals(10.0, boundaries.minLatitude(), 0.001);
        assertEquals(20.0, boundaries.maxLatitude(), 0.001);
        assertEquals(10.0, boundaries.minLongitude(), 0.001);
        assertEquals(20.0, boundaries.maxLongitude(), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureBoundariesRejectNullCoordinatesList() {
        new Boundaries(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureBoundariesRejectEmptyCoordinatesList() {
        new Boundaries(Collections.emptyList());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureBoundariesRejectListsWithLessThanFourCoordinates() {
        new Boundaries(Arrays.asList(
                new Coordinates(10, 10, 100),
                new Coordinates(10, 20, 100),
                new Coordinates(20, 10, 100)
        ));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureBoundariesRejectDuplicatedGeographicPoints() {
        new Boundaries(Arrays.asList(
                new Coordinates(10, 10, 100),
                new Coordinates(10, 10, 200),
                new Coordinates(20, 10, 100),
                new Coordinates(20, 20, 100)
        ));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureBoundariesRejectNullCoordinateEntries() {
        new Boundaries(Arrays.asList(
                new Coordinates(10, 10, 100),
                null,
                new Coordinates(20, 20, 100),
                new Coordinates(20, 10, 100)
        ));
    }

    @Test
    public void ensureBoundariesEquality() {
        Boundaries b1 = new Boundaries(validCoordinates());
        Boundaries b2 = new Boundaries(validCoordinates());

        assertEquals(b1, b2);
    }

    private List<Coordinates> validCoordinates() {
        return Arrays.asList(
                new Coordinates(10, 10, 100),
                new Coordinates(10, 20, 100),
                new Coordinates(20, 20, 100),
                new Coordinates(20, 10, 100)
        );
    }
}
