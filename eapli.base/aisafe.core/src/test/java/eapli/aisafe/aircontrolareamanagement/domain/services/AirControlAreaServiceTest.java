package eapli.aisafe.aircontrolareamanagement.domain.services;

import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.airportmanagement.domain.Coordinates;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AirControlAreaServiceTest {

    @Test
    public void ensureServiceCanBeCreated() {
        AirControlAreaRepository repo = mock(AirControlAreaRepository.class);
        AirControlAreaService service = new AirControlAreaService(repo);

        assertNotNull(service);
    }

    @Test
    public void ensureServiceDelegatesOverlapCheckToRepository() {
        AirControlAreaRepository repo = mock(AirControlAreaRepository.class);

        AirControlAreaService service = new AirControlAreaService(repo);
        Boundaries boundaries = new Boundaries(Arrays.asList(
                new Coordinates(10, 10, 100),
                new Coordinates(10, 20, 100),
                new Coordinates(20, 20, 100),
                new Coordinates(20, 10, 100)
        ));
        when(repo.findOverlappingCoordinates(boundaries)).thenReturn(true);

        assertTrue(service.findOverlappingCoordinates(boundaries));
        verify(repo).findOverlappingCoordinates(boundaries);
    }

    @Test
    public void ensureServiceReturnsRepositoryDecision() {
        AirControlAreaRepository repo = mock(AirControlAreaRepository.class);

        AirControlAreaService service = new AirControlAreaService(repo);
        Boundaries boundaries = new Boundaries(Arrays.asList(
                new Coordinates(10, 10, 100),
                new Coordinates(10, 20, 100),
                new Coordinates(20, 20, 100),
                new Coordinates(20, 10, 100)
        ));
        when(repo.findOverlappingCoordinates(boundaries)).thenReturn(false);

        assertFalse(service.findOverlappingCoordinates(boundaries));
        verify(repo).findOverlappingCoordinates(boundaries);
    }
}
