package eapli.aisafe.pilotmanagement.application;

import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.aisafe.pilotmanagement.repositories.PilotRepository;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.aisafe.userprofilemanagement.domain.UserProfile;
import eapli.aisafe.userprofilemanagement.repositories.UserProfileRepository;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

/**
 * Application controller for US077 — Remove a Pilot (soft deactivation).
 *
 * <p>Exposes two public commands to the UI layer:</p>
 * <ul>
 *   <li>{@link #activePilotsOfCompany()} — returns the active pilot roster for the
 *       authenticated collaborator's company, used to populate the UI selection list;</li>
 *   <li>{@link #deactivatePilot(Pilot)} — validates all invariants and delegates the
 *       status change to the EAPLI framework's {@link UserManagementService}.</li>
 * </ul>
 *
 * <h2>Design decisions</h2>
 * <ul>
 *   <li><b>GRASP Controller:</b> this class coordinates the full use-case flow (authorization,
 *       context resolution, cross-aggregate invariant, and deactivation delegation) without
 *       containing any domain or persistence logic itself.</li>
 *   <li><b>DDD — aggregate boundary:</b> the {@code Pilot} aggregate is <em>never modified</em>;
 *       deactivation is performed exclusively on {@code SystemUser.active} via
 *       {@link UserManagementService}, preserving historical traceability for past flights (AC4).</li>
 *   <li><b>SOLID — DIP:</b> the controller depends on repository <em>interfaces</em> and the
 *       framework service abstraction; no JPA-specific class appears here.</li>
 *   <li><b>ACID:</b> the flight-plan invariant check and the {@code UserManagementService.deactivateUser}
 *       call happen within the same request scope so that no race condition can occur between them.</li>
 *   <li><b>Tell, Don't Ask:</b> the company context is derived from the authenticated session —
 *       the actor is never prompted to select a company (AC1).</li>
 * </ul>
 */
@UseCaseController
public class RemovePilotController {

    // ── Dependencies ────────────────────────────────────────────────────────

    private final AuthorizationService authz;
    private final ATCCollaboratorRepository atcRepo;
    private final PilotRepository pilotRepo;
    private final FlightRepository flightRepo;
    private final UserProfileRepository userProfileRepo;
    private final UserManagementService userManagementService;

    // ── No-arg constructor (production wiring via static registries) ─────────

    /**
     * Production constructor. Dependencies are resolved from the framework's
     * static registries ({@link AuthzRegistry}, {@link PersistenceContext}).
     */
    public RemovePilotController() {
        final RepositoryFactory factory = PersistenceContext.repositories();
        this.authz               = AuthzRegistry.authorizationService();
        this.userManagementService = AuthzRegistry.userService();
        this.atcRepo             = factory.atcCollaborators();
        this.pilotRepo           = factory.pilots();
        this.flightRepo          = factory.flights();
        this.userProfileRepo     = factory.userProfiles();
    }

    // ── Package-private constructor (testability / Mockito) ──────────────────

    /**
     * Package-private constructor for unit tests. Allows injecting mock
     * implementations of all dependencies without touching the static registries.
     */
    RemovePilotController(final AuthorizationService authz,
                          final ATCCollaboratorRepository atcRepo,
                          final PilotRepository pilotRepo,
                          final FlightRepository flightRepo,
                          final UserProfileRepository userProfileRepo,
                          final UserManagementService userManagementService) {
        this.authz               = authz;
        this.atcRepo             = atcRepo;
        this.pilotRepo           = pilotRepo;
        this.flightRepo          = flightRepo;
        this.userProfileRepo     = userProfileRepo;
        this.userManagementService = userManagementService;
    }

    // ── Public Commands ──────────────────────────────────────────────────────

    /**
     * Returns the first 50 active pilots that belong to the authenticated
     * collaborator's company.
     *
     * <p>Authorization is verified first (defense-in-depth). The company context
     * is resolved automatically from the authenticated session via
     * {@link ATCCollaboratorRepository} — the actor is never prompted to select a
     * company (AC1 + AC2).</p>
     *
     * <p>The hardcoded {@code (0, 50)} range is intentional: this list is a
     * <em>selection widget</em>, not a pageable report. The actor picks one pilot
     * by number; interactive pagination would break that UX.</p>
     *
     * @return active pilots belonging to the resolved company (at most 50 records)
     * @throws IllegalStateException if the authenticated user has no active session
     *                               or is not registered as an ATC Collaborator
     */
    public Iterable<Pilot> activePilotsOfCompany() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final Long companyId = resolveCompanyId();

        return pilotRepo.findActiveByCompanyId(companyId, 0, 50);
    }

    /**
     * Soft-deactivates the given pilot by setting {@code SystemUser.active = false}
     * via the EAPLI framework's {@link UserManagementService}.
     *
     * <p>Pre-conditions verified before any state mutation:</p>
     * <ol>
     *   <li>The caller must be an authenticated {@code AIR_TRANSPORT_COMPANY_COLLABORATOR}
     *       (authorization, defense-in-depth).</li>
     *   <li>The pilot must belong to the authenticated collaborator's company (AC2 —
     *       roster ownership invariant).</li>
     *   <li>The pilot must have no active/pending flight plans (AC3 — flight plan
     *       invariant, checked via a single EXISTS query at the database level).</li>
     * </ol>
     *
     * <p>The {@code Pilot} aggregate row is <b>not modified</b>. Because
     * {@link PilotRepository#findActiveByCompanyId} already filters by
     * {@code su.active = true}, the deactivated pilot is automatically excluded
     * from all future roster queries without any additional changes (AC4).</p>
     *
     * @param pilot the pilot to deactivate; must not be {@code null}
     * @throws IllegalStateException if the pilot belongs to a different company,
     *                               or if the pilot has pending flight plans
     */
    public void deactivatePilot(final Pilot pilot) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        // AC2 — Roster Ownership: pilot must belong to the session-resolved company
        final Long companyId = resolveCompanyId();
        if (!pilot.companyId().equals(companyId)) {
            throw new IllegalStateException("Pilot does not belong to your company.");
        }

        // AC3 — Flight Plan Invariant: single EXISTS query; no Flight loaded into heap
        if (flightRepo.hasActivePlanForPilot(pilot)) {
            throw new IllegalStateException("Cannot deactivate pilot with assigned flight plans.");
        }

        // Resolve the UserProfile linked to this pilot and retrieve the SystemUser
        final UserProfile userProfile = userProfileRepo
                .findByEmail(pilot.userProfileId().toString())
                .orElseThrow(() -> new IllegalStateException(
                        "UserProfile not found for pilot: " + pilot.userProfileId()));

        final SystemUser systemUser = userProfile.systemUser();

        // AC4 — Soft Deactivation via the EAPLI identity layer
        // The Pilot row is NOT modified. SystemUser.active = false is persisted
        // by UserManagementService. Historical Flight records are preserved.
        userManagementService.deactivateUser(systemUser);
    }

    // ── Private Helpers ──────────────────────────────────────────────────────

    /**
     * Resolves the {@code AirTransportCompany} identity from the currently
     * authenticated session.
     *
     * <p>Uses {@link ATCCollaboratorRepository#findByEmail} to locate the
     * collaborator record, then delegates to
     * {@code atcCollab.airTransportCompany().identity()} (Tell, Don't Ask).
     * An absent collaborator record is treated as a data-integrity error (i.e.,
     * a logged-in user who is not a registered collaborator) and fails fast.</p>
     *
     * @return the company identifier associated with the authenticated collaborator
     * @throws IllegalStateException if there is no active session or if the
     *                               authenticated user is not a registered ATC Collaborator
     */
    private Long resolveCompanyId() {
        final SystemUser sessionUser = authz.session()
                .orElseThrow(() -> new IllegalStateException("No active session found."))
                .authenticatedUser();

        final ATCCollaborator atcCollab = atcRepo
                .findByEmail(sessionUser.email().toString())
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated user is not registered as a valid ATC Collaborator."));

        return atcCollab.airTransportCompany().identity();
    }
}
