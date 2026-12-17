package eapli.aisafe.registercollaborator.repositories;

import java.util.Optional;

import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.framework.domain.repositories.DomainRepository;
import eapli.framework.domain.repositories.LockableDomainRepository;

/**
 * Repository abstraction for the ATCCollaborator aggregate.
 */
public interface ATCCollaboratorRepository extends DomainRepository<Long, ATCCollaborator>, LockableDomainRepository<Long, ATCCollaborator> {

	/**
	 * Find the ATC collaborator associated with the given user email (identity of UserProfile).
	 *
	 * @param email the email to search for
	 * @return optional with the collaborator if found
	 */
	Optional<ATCCollaborator> findByEmail(String email);

	/**
	 * Only returns ACTIVE collaborators of a certain company.
	 * Includes pagination parameters to prevent memory exhaustion when retrieving large datasets.
	 *
	 * @param company the Air Transport Company
	 * @param page the page number (0-based index)
	 * @param limit the maximum number of results to return per page
	 * @return an iterable of active ATC collaborators for the given page
	 */
	Iterable<ATCCollaborator> findActiveByCompany(AirTransportCompany company, int page, int limit);
}