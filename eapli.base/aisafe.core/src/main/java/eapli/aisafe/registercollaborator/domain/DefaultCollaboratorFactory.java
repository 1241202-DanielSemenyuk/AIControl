package eapli.aisafe.registercollaborator.domain;

import eapli.aisafe.userprofilemanagement.domain.UserProfile;
import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;

/**
 * Concrete implementation of CollaboratorFactory.
 * Encapsulates all creation logic and type-based decision-making,
 * so the controller doesn't need to know about specific entity types.
 */
public class DefaultCollaboratorFactory implements CollaboratorFactory {

	@Override
	public Collaborator createCollaborator(final CollaboratorType type, final UserProfile userProfile, final Object target) {
		if (userProfile == null) {
			throw new IllegalArgumentException("User profile cannot be null");
		}
		if (type == null) {
			throw new IllegalArgumentException("Collaborator type cannot be null");
		}
		if (target == null) {
			throw new IllegalArgumentException("Target entity cannot be null");
		}

		return switch (type) {
			case FLIGHT_CONTROL -> {
				if (!(target instanceof AirControlArea airControlArea)) {
					throw new IllegalArgumentException("For FLIGHT_CONTROL type, target must be an AirControlArea");
				}
				yield new FlightControlOperator(userProfile, airControlArea);
			}
			case ATC_COLLABORATOR -> {
				if (!(target instanceof AirTransportCompany airTransportCompany)) {
					throw new IllegalArgumentException("For ATC_COLLABORATOR type, target must be an AirTransportCompany");
				}
				yield new ATCCollaborator(userProfile, airTransportCompany);
			}
		};
	}
}

