package eapli.aisafe.airportmanagement.domain;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class AirportTest {

    private AirportName validName;
    private IATAAirportCode validIata;
    private ICAOAirportCode validIcao;
    private Coordinates validCoordinates;
    private Town validTown;

    private AirControlArea validDummyAca;
    private AirControlArea outOfBoundsDummyAca;

    @Before
    public void setUp() {
        // Arrange - Create valid Value Objects to be used across all tests
        this.validName = new AirportName("Francisco Sa Carneiro");
        this.validIata = new IATAAirportCode("OPO");
        this.validIcao = new ICAOAirportCode("LPPR");

        // Coordinates include Latitude, Longitude, and Elevation (in meters)
        this.validCoordinates = new Coordinates(41.235, -8.678, 69);
        this.validTown = new Town("Porto", 1L);

        // Manual Stub simulating an ACA that contains the coordinates
        this.validDummyAca = new AirControlArea() {
            @Override
            public boolean contains(Coordinates coordinates) {
                return true;
            }
        };

        // Manual Stub simulating an ACA where the coordinates fall outside its boundaries
        this.outOfBoundsDummyAca = new AirControlArea() {
            @Override
            public boolean contains(Coordinates coordinates) {
                return false;
            }
        };
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotBeCreatedWithNullName() {
        new Airport(null, validIata, validIcao, validCoordinates, validTown, validDummyAca);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotBeCreatedWithNullTown() {
        new Airport(validName, validIata, validIcao, validCoordinates, null, validDummyAca);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotBeCreatedWithNullAirControlArea() {
        new Airport(validName, validIata, validIcao, validCoordinates, validTown, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotBeCreatedWithNullIata() {
        // Act - Attempt to create with null IATA
        new Airport(validName, null, validIcao, validCoordinates, validTown, validDummyAca);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotBeCreatedWithNullIcao() {
        // Act - Attempt to create with null ICAO
        new Airport(validName, validIata, null, validCoordinates, validTown, validDummyAca);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotBeCreatedWithNullCoordinates() {
        // Act - Attempt to create with null Coordinates
        new Airport(validName, validIata, validIcao, null, validTown, validDummyAca);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAirportCannotBeCreatedOutsideAcaBoundaries() {
        // Act - Attempt to create with an ACA that rejects the geographical coordinates
        new Airport(validName, validIata, validIcao, validCoordinates, validTown, outOfBoundsDummyAca);
    }

    @Test
    public void ensureAirportIsCreatedWithValidParameters() {
        // Act - Create with all valid parameters and matching boundaries
        Airport subject = new Airport(validName, validIata, validIcao, validCoordinates, validTown, validDummyAca);

        // Assert - The object should be instantiated successfully
        assertNotNull("Airport instance should not be null", subject);
        assertEquals("The town country id should be preserved", Long.valueOf(1L), subject.town().countryId());
    }
}