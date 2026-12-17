package eapli.aisafe.persistence.impl.inmemory;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.stream.StreamSupport;

/**
 * In-memory repository implementation for AirControlArea aggregate.
 */
public class InMemoryAirControlAreaRepository extends InMemoryDomainRepository<AirControlArea, Long>
        implements AirControlAreaRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public boolean findOverlappingCoordinates(Boundaries boundaries) {
        // Retrieve all existing areas and check if any overlap with the new boundaries
        return StreamSupport.stream(findAll().spliterator(), false)
                .anyMatch(existingArea -> isOverlapping(existingArea.boundaries(), boundaries));
    }

    @Override
    public void flush() {
        // In-memory repository: no flush needed
    }

    @Override
    public void refresh(final AirControlArea entity) {
        // In-memory repository: no refresh needed
    }

    /**
     * Logic to check if two bounding boxes overlap in 2D (Latitude and Longitude).
     * Two ranges [minA, maxA] and [minB, maxB] overlap if (minA <= maxB AND maxA >= minB).
     */
    private boolean isOverlapping(Boundaries a, Boundaries b) {
        boolean latOverlaps = a.minLatitude() <= b.maxLatitude() && a.maxLatitude() >= b.minLatitude();
        boolean lonOverlaps = a.minLongitude() <= b.maxLongitude() && a.maxLongitude() >= b.minLongitude();

        return latOverlaps && lonOverlaps;
    }
}