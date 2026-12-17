package eapli.aisafe.registercollaborator.domain;

import eapli.aisafe.userprofilemanagement.domain.UserProfile;

/**
 * Abstract factory interface to create collaborator-related entities.
 * Encapsulates all creation logic; the controller only needs to specify the type and required data.
 */
public interface CollaboratorFactory {

	/**
	 * Creates a collaborator based on the type.
	 *
	 * @param type the type of collaborator to create (FLIGHT_CONTROL or ATC_COLLABORATOR)
	 * @param userProfile the user profile for the collaborator
	 * @param target the related entity (AirControlArea for FLIGHT_CONTROL, AirTransportCompany for ATC_COLLABORATOR)
	 * @return a new Collaborator instance
	 * @throws IllegalArgumentException if parameters are invalid or type-parameter mismatch occurs
	 */
	Collaborator createCollaborator(CollaboratorType type, UserProfile userProfile, Object target);
}
