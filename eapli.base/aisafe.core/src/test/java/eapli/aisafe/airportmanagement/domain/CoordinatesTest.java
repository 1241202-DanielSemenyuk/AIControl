package eapli.aisafe.airportmanagement.domain;

import org.junit.Test;
import static org.junit.Assert.*;

public class CoordinatesTest {

    // --- Elevation Tests ---

    @Test(expected = IllegalArgumentException.class)
    public void ensureElevationMustBePositive() {
        // Arrange
        double invalidElevation = 0;

        // Act
        new Coordinates(41.1, -8.6, invalidElevation);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureElevationCannotBeNegative() {
        // Arrange
        double negativeElevation = -10;

        // Act
        new Coordinates(41.1, -8.6, negativeElevation);
    }

    // --- Latitude Tests ---

    @Test(expected = IllegalArgumentException.class)
    public void ensureLatitudeCannotExceedUpperLimit() {
        // Arrange
        double invalidLat = 90.0001;

        // Act
        new Coordinates(invalidLat, -8.6, 100);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureLatitudeCannotExceedLowerLimit() {
        // Arrange
        double invalidLat = -90.0001;

        // Act
        new Coordinates(invalidLat, -8.6, 100);
    }

    // --- Longitude Tests ---

    @Test(expected = IllegalArgumentException.class)
    public void ensureLongitudeCannotExceedUpperLimit() {
        // Arrange
        double invalidLon = 180.0001;

        // Act
        new Coordinates(41.1, invalidLon, 100);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureLongitudeCannotExceedLowerLimit() {
        // Arrange
        double invalidLon = -180.0001;

        // Act
        new Coordinates(41.1, invalidLon, 100);
    }

    @Test
    public void ensureLatitudeUpperLimitIsAccepted() {
        Coordinates subject = new Coordinates(90.0, -8.6, 100.0);

        assertNotNull(subject);
        assertEquals(90.0, subject.latitude(), 0.0001);
    }

    @Test
    public void ensureLatitudeLowerLimitIsAccepted() {
        Coordinates subject = new Coordinates(-90.0, -8.6, 100.0);

        assertNotNull(subject);
        assertEquals(-90.0, subject.latitude(), 0.0001);
    }

    @Test
    public void ensureLongitudeUpperLimitIsAccepted() {
        Coordinates subject = new Coordinates(41.1, 180.0, 100.0);

        assertNotNull(subject);
        assertEquals(180.0, subject.longitude(), 0.0001);
    }

    @Test
    public void ensureLongitudeLowerLimitIsAccepted() {
        Coordinates subject = new Coordinates(41.1, -180.0, 100.0);

        assertNotNull(subject);
        assertEquals(-180.0, subject.longitude(), 0.0001);
    }

    // --- Success Case ---

    @Test
    public void ensureValidCoordinatesAreInstantiated() {
        // Arrange
        double validLat = 41.1496;
        double validLon = -8.6109;
        double validElev = 70.0;

        // Act
        Coordinates subject = new Coordinates(validLat, validLon, validElev);

        // Assert
        assertNotNull(subject);
        assertTrue(Math.abs(validLat - subject.latitude()) < 0.001);
        assertTrue(Math.abs(validLon - subject.longitude()) < 0.001);
        assertEquals(validElev, subject.elevation(), 0.001);
    }

    @Test
    public void ensureExtremeValidCoordinatesAreInstantiated() {
        Coordinates subject = new Coordinates(-90.0, 180.0, 1.0);

        assertNotNull(subject);
        assertEquals(-90.0, subject.latitude(), 0.0001);
        assertEquals(180.0, subject.longitude(), 0.0001);
        assertEquals(1.0, subject.elevation(), 0.0001);
    }
}