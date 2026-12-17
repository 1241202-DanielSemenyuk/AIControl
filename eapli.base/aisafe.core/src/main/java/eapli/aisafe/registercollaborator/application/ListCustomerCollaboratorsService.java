package eapli.aisafe.registercollaborator.application;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.domain.FlightControlOperator;
import eapli.aisafe.registercollaborator.dto.CollaboratorDTO;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.aisafe.registercollaborator.repositories.FlightControlEntityRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure application service for the Reporting Use Case (US062).
 * Orchestrates pagination, DTO conversion (via the domain) and security.
 */
public class ListCustomerCollaboratorsService {

    // 1. Injeção de Segurança
    private final AuthorizationService authz = AuthzRegistry.authorizationService();

    // 2. Injeção de Repositórios
    private final ATCCollaboratorRepository atcCollabRepo = PersistenceContext.repositories().atcCollaborators();
    private final FlightControlEntityRepository flightCollabRepo = PersistenceContext.repositories().flightControlEntities();

    /**
     * Returns the paginated and transformed list of collaborators of an Air Transport Company.
     */
    public Iterable<CollaboratorDTO> activeCollaboratorsForCompany(final AirTransportCompany company, int page, int limit) {

        // A. Authorization rule enforcement
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);

        // B. Paginated read transaction operation
        final Iterable<ATCCollaborator> collaborators = atcCollabRepo.findActiveByCompany(company, page, limit);

        // C. DTO transformation via Information Expert (the entity creates its own DTO)
        final List<CollaboratorDTO> result = new ArrayList<>();
        collaborators.forEach(e -> result.add(e.toDTO()));

        return result;
    }

    /**
     * Returns the paginated and transformed list of collaborators of an Air Control Area.
     */
    public Iterable<CollaboratorDTO> activeCollaboratorsForArea(final AirControlArea area, int page, int limit) {

        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);

        final Iterable<FlightControlOperator> collaborators = flightCollabRepo.findActiveByArea(area, page, limit);

        // C. DTO transformation via Information Expert (the entity creates its own DTO)
        final List<CollaboratorDTO> result = new ArrayList<>();
        collaborators.forEach(e -> result.add(e.toDTO()));

        return result;
    }
}