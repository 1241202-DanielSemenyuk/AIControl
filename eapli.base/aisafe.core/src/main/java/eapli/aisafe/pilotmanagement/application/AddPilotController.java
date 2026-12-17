package eapli.aisafe.pilotmanagement.application;

import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.pilotmanagement.application.dto.PilotDTO;
import eapli.aisafe.pilotmanagement.application.dto.AircraftModelDTO;
import eapli.aisafe.pilotmanagement.application.dto.AircraftModelDTOMapper;
import java.util.ArrayList;
import java.util.List;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.aisafe.usermanagement.application.UserRegistrationService;
import eapli.aisafe.usermanagement.application.SystemUserRegistrationService;
import eapli.aisafe.usermanagement.application.policies.UserPolicyFactory;
import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.pubsub.impl.inprocess.service.InProcessPubSub;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;

import java.util.Set;

@UseCaseController
public class AddPilotController {

    private final AuthorizationService authz;
    private final ATCCollaboratorRepository atcCollaboratorRepository;
    private final AirCraftModelRepository aircraftModelRepository;
    private final RegisterPilotService registerPilotService;

    public AddPilotController(final AuthorizationService authz,
                              final RepositoryFactory repoFactory,
                              final RegisterPilotService registerPilotService) {
        this.authz = authz;
        this.atcCollaboratorRepository = repoFactory.atcCollaborators();
        this.aircraftModelRepository = repoFactory.aircraftModels();
        this.registerPilotService = registerPilotService;
    }

    public AddPilotController() {
        this(AuthzRegistry.authorizationService(),
             PersistenceContext.repositories(),
             new RegisterPilotService(
                     new UserRegistrationService(
                             new SystemUserRegistrationService(
                                     new UserPolicyFactory(PersistenceContext.repositories().aisafeDomains()),
                                     AuthzRegistry.userService(),
                                     PersistenceContext.repositories().users()),
                             InProcessPubSub.publisher()),
                     PersistenceContext.repositories()));
    }

    public Iterable<AircraftModelDTO> availableAircraftModels() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        return AircraftModelDTOMapper.toDTO(aircraftModelRepository.findAll());
    }

    public PilotDTO addPilot(final UserRegistryDTO dto, final Set<Long> selectedModelIds) {
        // 1. Authorization — must be an ATC Collaborator
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        // 2. Company context resolution — automatic from the authenticated session (AC2)
        final Long companyId = resolveCompanyId();

        // 3. Delegate to Service
        return registerPilotService.registerPilot(dto, selectedModelIds, companyId);
    }

    private Long resolveCompanyId() {
        final SystemUser sessionUser = authz.session()
                .orElseThrow(() -> new IllegalStateException("No active session found."))
                .authenticatedUser();

        final ATCCollaborator collaborator = atcCollaboratorRepository
                .findByEmail(sessionUser.email().toString())
                .orElseThrow(() -> new IllegalStateException(
                        "The authenticated user is not registered as a valid ATC Collaborator."));

        return collaborator.airTransportCompany().identity();
    }
}
