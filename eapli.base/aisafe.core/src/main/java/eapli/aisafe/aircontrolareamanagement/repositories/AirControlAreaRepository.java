package eapli.aisafe.aircontrolareamanagement.repositories;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;
import eapli.aisafe.airportmanagement.domain.Coordinates;
import eapli.framework.domain.repositories.DomainRepository;
import eapli.framework.domain.repositories.LockableDomainRepository;

import java.util.List;

public interface AirControlAreaRepository extends DomainRepository<Long, AirControlArea>, LockableDomainRepository<Long, AirControlArea> {

    /**
     * Finds overlapping air control areas.
     *
     * @param boundaries of the area to check.
     * @return true or false
     */
    boolean findOverlappingCoordinates(Boundaries boundaries);

    /**
     * Flushes pending changes to the database to ensure generated IDs are synchronized.
     */
    void flush();

    /**
     * Refreshes the given entity to ensure its generated identity is synchronized.
     * This is useful after saving an entity with auto-generated IDs.
     *
     * @param entity the entity to refresh
     */
    void refresh(AirControlArea entity);
}
