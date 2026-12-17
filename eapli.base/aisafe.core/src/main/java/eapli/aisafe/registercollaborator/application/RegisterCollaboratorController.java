package eapli.aisafe.registercollaborator.application;

import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.registercollaborator.domain.*;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.aisafe.registercollaborator.repositories.FlightControlEntityRepository;
import eapli.aisafe.usermanagement.application.UserRegistrationService;
import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.aisafe.userprofilemanagement.domain.UserProfile;
import eapli.aisafe.userprofilemanagement.repositories.UserProfileRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.util.Optional;

/**
 * Controller for registering collaborators.
 * Uses CollaboratorFactory to encapsulate all creation logic.
 */
public class RegisterCollaboratorController {

	private final AuthorizationService authz;
	private final TransactionalContext transaction;
	private final CollaboratorFactory collaboratorFactory;
	private final UserProfileRepository userProfileRepo;
	private final ATCCollaboratorRepository atcCollaboratorRepository;
	private final FlightControlEntityRepository flightControlOperatorRepository;
	private final UserRegistrationService userRegistrationService;

	public RegisterCollaboratorController(final AuthorizationService authz, final RepositoryFactory repoFactory,
			final UserRegistrationService userRegistrationService) {
		this.authz = authz;
		this.transaction = repoFactory.newTransactionalContext();
		this.collaboratorFactory = new DefaultCollaboratorFactory();
		this.userProfileRepo = repoFactory.userProfiles();
		this.atcCollaboratorRepository = repoFactory.atcCollaborators();
		this.flightControlOperatorRepository = repoFactory.flightControlEntities();
		this.userRegistrationService = userRegistrationService;
	}

	public SystemUser registerSystemUser(final UserRegistryDTO dto) {
		authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR);
		return userRegistrationService.registerUser(dto);
	}

	/**
	 * Registers a collaborator based on type and related entity.
	 * The factory encapsulates all decision logic - this method simply delegates.
	 *
	 * @param collaboratorType the type (FLIGHT_CONTROL or ATC_COLLABORATOR)
	 * @param userProfile the user profile
	 * @param target the related entity (AirControlArea or AirTransportCompany)
	 * @return true if registration was successful
	 */
	public boolean registerCollaborator(final CollaboratorType collaboratorType,
										final UserProfile userProfile,
										final Object target) {

		authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR);

		transaction.beginTransaction();

		try {

			resolveManagedTarget(collaboratorType, target);
			Collaborator collaborator = collaboratorFactory.createCollaborator(collaboratorType, userProfile, target);

			// Save to the appropriate repository based on the collaborator type
			if (collaborator instanceof FlightControlOperator flightControlOperator) {
				flightControlOperatorRepository.save(flightControlOperator);
			} else if (collaborator instanceof ATCCollaborator atcCollaborator) {
				atcCollaboratorRepository.save(atcCollaborator);
			}

			transaction.commit();

		} catch (Exception e) {
			transaction.rollback();
			throw e;
		} finally {
			transaction.close();
		}

		System.out.println("\nCollaborator successfully registered.\n");
		return true;
	}

	private void resolveManagedTarget(final CollaboratorType collaboratorType, final Object target) {
		// Validate that the target has a valid identity.
		// The JPA session will automatically reattach it to the current transaction context.
		switch (collaboratorType) {
			case FLIGHT_CONTROL -> {
				if (!(target instanceof AirControlArea airControlArea)) {
					throw new IllegalArgumentException("For FLIGHT_CONTROL type, target must be an AirControlArea");
				}
				if (airControlArea.identity() == null) {
					throw new IllegalArgumentException("AirControlArea must be persisted with a valid identity before registering a collaborator");
				}
			}
			case ATC_COLLABORATOR -> {
				if (!(target instanceof AirTransportCompany airTransportCompany)) {
					throw new IllegalArgumentException("For ATC_COLLABORATOR type, target must be an AirTransportCompany");
				}
				if (airTransportCompany.identity() == null) {
					throw new IllegalArgumentException("AirTransportCompany must be persisted with a valid identity before registering a collaborator");
				}
			}
		}
	}

	public Optional<UserProfile> getUserProfile(SystemUser createdSysUser) {

		return userProfileRepo.findByEmail(createdSysUser.email().toString());
	}
}


