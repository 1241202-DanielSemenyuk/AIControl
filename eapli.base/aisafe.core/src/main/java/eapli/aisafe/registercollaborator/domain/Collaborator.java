package eapli.aisafe.registercollaborator.domain;

import eapli.aisafe.userprofilemanagement.domain.UserProfile;

/**
 * Interface representing a collaborator (common interface for FlightControlOperator and ATCCollaborator).
 */
public interface Collaborator {

    UserProfile userProfile();

}

