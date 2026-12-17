package eapli.aisafe.aircontrolareamanagement.domain;

import eapli.aisafe.aircontrolareamanagement.DTO.CoordinateInputDTO;
import eapli.aisafe.airportmanagement.domain.Coordinates;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class AirControlAreaFactoryTest {

    @Test
    public void ensureBuildBoundariesWorks() {
        AirControlAreaFactory factory = new AirControlAreaFactory();
        List<CoordinateInputDTO> inputs = validInputs();

        Boundaries boundaries = factory.buildBoundaries(inputs);

        assertNotNull(boundaries);
        assertEquals(4, boundaries.obtainCoordinateList().size());
        assertEquals(10.0, boundaries.obtainCoordinateList().get(0).latitude(), 0.001);
    }

    @Test
    public void ensureCreateAirControlAreaWorks() {
        AirControlAreaFactory factory = new AirControlAreaFactory();
        Boundaries boundaries = new Boundaries(Arrays.asList(
                new Coordinates(10, 10, 100),
                new Coordinates(10, 20, 100),
                new Coordinates(20, 20, 100),
                new Coordinates(20, 10, 100)
        ));

        AirControlArea aca = factory.createAirControlArea(boundaries);

        assertNotNull(aca);
        assertEquals(boundaries, aca.boundaries());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureBuildBoundariesRejectsNullList() {
        new AirControlAreaFactory().buildBoundaries(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureBuildBoundariesRejectsInvalidNumberOfPoints() {
        new AirControlAreaFactory().buildBoundaries(Arrays.asList(
                new CoordinateInputDTO(10.0, 10.0, 100),
                new CoordinateInputDTO(10.0, 20.0, 100),
                new CoordinateInputDTO(20.0, 20.0, 100)
        ));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureBuildBoundariesRejectsDuplicatedGeographicPoints() {
        new AirControlAreaFactory().buildBoundaries(Arrays.asList(
                new CoordinateInputDTO(10.0, 10.0, 100),
                new CoordinateInputDTO(10.0, 10.0, 200),
                new CoordinateInputDTO(20.0, 20.0, 100),
                new CoordinateInputDTO(20.0, 10.0, 100)
        ));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void ensureBuildThrowsException() {
        AirControlAreaFactory factory = new AirControlAreaFactory();
        factory.build();
    }

    private List<CoordinateInputDTO> validInputs() {
        return Arrays.asList(
                new CoordinateInputDTO(10.0, 10.0, 100),
                new CoordinateInputDTO(10.0, 20.0, 100),
                new CoordinateInputDTO(20.0, 20.0, 100),
                new CoordinateInputDTO(20.0, 10.0, 100)
        );
    }
}
