package eapli.aisafe.registercollaborator.application;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.airtransportcompany.repositories.AirTransportCompanyRepository;
import eapli.aisafe.registercollaborator.dto.CollaboratorDTO;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

/**
 * Controller for US062 - List customer's collaborators.
 * Refactored to implement the Application Service and DTO Patterns.
 */
@UseCaseController
public class ListCustomerCollaboratorsController {

    private final AuthorizationService authz;
    private final AirTransportCompanyRepository companyRepo;
    private final AirControlAreaRepository areaRepo;

    // 1. Injeção do nosso novo Serviço Orquestrador
    private final ListCustomerCollaboratorsService service;

    /**
     * Constructor for Unit Testing with Dependency Injection (Mocks).
     */
    public ListCustomerCollaboratorsController(final AuthorizationService authz,
                                               final AirTransportCompanyRepository companyRepo,
                                               final AirControlAreaRepository areaRepo,
                                               final ListCustomerCollaboratorsService service) {
        this.authz = authz;
        this.companyRepo = companyRepo;
        this.areaRepo = areaRepo;
        this.service = service;
    }

    /**
     * Default constructor for production.
     */
    public ListCustomerCollaboratorsController() {
        this.authz = AuthzRegistry.authorizationService();
        this.companyRepo = PersistenceContext.repositories().airTransportCompanies();
        this.areaRepo = PersistenceContext.repositories().airControlAreas();
        // Inicializamos o Application Service
        this.service = new ListCustomerCollaboratorsService();
    }

    public Iterable<AirTransportCompany> availableCompanies() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);
        return companyRepo.findAll();
    }

    public Iterable<AirControlArea> availableAirControlAreas() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);
        return areaRepo.findAll();
    }

    /**
     * Lists all active collaborators belonging to a specific Air Transport Company.
     * Uses Application Service to return DTOs and enforce memory-safe pagination.
     *
     * @param company the selected company.
     * @param page the zero-based page index.
     * @param limit the maximum amount of results per page.
     * @return an Iterable of CollaboratorDTO.
     */
    public Iterable<CollaboratorDTO> activeCollaboratorsForCompany(AirTransportCompany company, int page, int limit) {
        if (company == null) {
            throw new IllegalArgumentException("Company cannot be null.");
        }
        // 2. Delegação total da lógica de negócio e transformação para o Serviço
        return service.activeCollaboratorsForCompany(company, page, limit);
    }

    /**
     * Lists all active collaborators belonging to a specific Air Control Area.
     * Uses Application Service to return DTOs and enforce memory-safe pagination.
     */
    public Iterable<CollaboratorDTO> activeCollaboratorsForArea(AirControlArea area, int page, int limit) {
        if (area == null) {
            throw new IllegalArgumentException("Area cannot be null.");
        }
        // 2. Delegação total da lógica de negócio e transformação para o Serviço
        return service.activeCollaboratorsForArea(area, page, limit);
    }
}