package eapli.aisafe.registercollaborator.repositories;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.registercollaborator.domain.FlightControlOperator;
import eapli.framework.domain.repositories.DomainRepository;
import eapli.framework.domain.repositories.LockableDomainRepository;

/**
 * Repository abstraction for the FlightControlOperator aggregate.
 */
public interface FlightControlEntityRepository extends DomainRepository<Long, FlightControlOperator>, LockableDomainRepository<Long, FlightControlOperator> {

    /**
     * Only returns ACTIVE flight control operators of a certain area.
     * Includes pagination parameters to prevent memory exhaustion when retrieving large datasets.
     *
     * @param area the Air Control Area
     * @param page the page number (0-based index)
     * @param limit the maximum number of results to return per page
     * @return an iterable of active flight control operators for the given page
     */
    Iterable<FlightControlOperator> findActiveByArea(AirControlArea area, int page, int limit);
}