package eapli.aisafe.pilotmanagement.application;

import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.pilotmanagement.application.dto.PilotDTO;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.framework.application.UseCaseController;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

@UseCaseController
public class ListPilotsController {

    private final AuthorizationService authz;
    private final ATCCollaboratorRepository atcRepo;
    private final ListPilotsService service;

    public ListPilotsController() {
        this.authz = AuthzRegistry.authorizationService();
        RepositoryFactory factory = PersistenceContext.repositories();
        this.atcRepo = factory.atcCollaborators();
        this.service = new ListPilotsService(factory);
    }

    // Package-private constructor for Mockito @InjectMocks
    ListPilotsController(AuthorizationService authz, ATCCollaboratorRepository atcRepo, ListPilotsService service) {
        this.authz = authz;
        this.atcRepo = atcRepo;
        this.service = service;
    }

    /**
     * Returns one page of active pilots belonging to the authenticated collaborator's company.
     *
     * <p>Pagination state (page index and page size) is owned by the caller (UI layer)
     * so this controller remains stateless and reusable. The company context is resolved
     * automatically from the authenticated session — the operator is never prompted to
     * select their company (AC1).</p>
     *
     * @param page     zero-based page index (must be >= 0)
     * @param pageSize maximum number of pilots per page (must be > 0)
     * @return a page of {@link PilotDTO}s for the resolved company
     */
    public Iterable<PilotDTO> allPilots(final int page, final int pageSize) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        UserSession session = authz.session().orElseThrow(() -> new IllegalStateException("No active session found."));
        SystemUser systemUser = session.authenticatedUser();
        EmailAddress email = systemUser.email();

        ATCCollaborator atcCollab = atcRepo.findByEmail(email.toString())
                .orElseThrow(() -> new IllegalStateException("Authenticated user is not an ATC Collaborator."));

        Long companyId = atcCollab.airTransportCompany().identity();

        return service.activePilotsOfCompany(companyId, page, pageSize);
    }
}
