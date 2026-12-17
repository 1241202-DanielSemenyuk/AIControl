package eapli.aisafe.pilotmanagement.repositories;

import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.framework.domain.repositories.DomainRepository;

import java.util.Optional;
import eapli.framework.general.domain.model.EmailAddress;

/**
 * Repository abstraction for the Pilot aggregate root.
 */
public interface PilotRepository extends DomainRepository<Long, Pilot> {
    Optional<Pilot> findByEmail(EmailAddress email);

    /**
     * Returns all pilots belonging to the given company (no active filter, no pagination).
     * Intended for test/bootstrap contexts only.
     * Prefer {@link #findActiveByCompanyId(Long, int, int)} for production use.
     */
    Iterable<Pilot> findByCompanyId(Long companyId);

    /**
     * Returns a page of all pilots belonging to the given company (no active filter).
     *
     * @param companyId the identifier of the AirTransportCompany
     * @param page      zero-based page index
     * @param pageSize  maximum number of records to return per page
     */
    Iterable<Pilot> findByCompanyId(Long companyId, int page, int pageSize);

    /**
     * Returns a page of pilots belonging to the given company whose underlying
     * {@code SystemUser} is active ({@code active = true}).
     *
     * <p>The filter is applied at the database level via a JPQL JOIN with
     * {@code UserProfile} and {@code SystemUser}, so no inactive records are
     * loaded into memory (memory-safe and ACID-correct).</p>
     *
     * @param companyId the identifier of the AirTransportCompany
     * @param page      zero-based page index
     * @param pageSize  maximum number of records to return per page
     */
    Iterable<Pilot> findActiveByCompanyId(Long companyId, int page, int pageSize);
}
