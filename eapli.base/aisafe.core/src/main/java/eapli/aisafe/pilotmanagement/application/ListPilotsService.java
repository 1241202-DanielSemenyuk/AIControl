package eapli.aisafe.pilotmanagement.application;

import eapli.aisafe.pilotmanagement.application.dto.PilotDTO;
import eapli.aisafe.pilotmanagement.application.dto.PilotDTOMapper;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.aisafe.pilotmanagement.repositories.PilotRepository;
import eapli.framework.application.ApplicationService;


@ApplicationService
public class ListPilotsService {

    private final PilotRepository pilotRepository;
    private final eapli.aisafe.airtransportcompany.repositories.AirTransportCompanyRepository companyRepository;
    private final eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository modelRepository;

    public ListPilotsService(final eapli.aisafe.infrastructure.persistence.RepositoryFactory repoFactory) {
        if (repoFactory == null) {
            throw new IllegalArgumentException("Repository factory cannot be null");
        }
        this.pilotRepository = repoFactory.pilots();
        this.companyRepository = repoFactory.airTransportCompanies();
        this.modelRepository = repoFactory.aircraftModels();
    }
    
    // Package-private constructor for Mockito @InjectMocks
    ListPilotsService() {
        this.pilotRepository = null;
        this.companyRepository = null;
        this.modelRepository = null;
    }

    /**
     * Returns a page of active pilots belonging to the given company, mapped to DTOs.
     *
     * <p>Pagination parameters are supplied by the caller (UI layer) so the service
     * remains stateless. The {@code page} index is zero-based.</p>
     *
     * @param companyId the identifier of the AirTransportCompany (resolved from the authenticated session)
     * @param page      zero-based page index
     * @param pageSize  maximum number of pilots to return per page
     */
    public Iterable<PilotDTO> activePilotsOfCompany(final Long companyId, final int page, final int pageSize) {
        Iterable<Pilot> pilots = pilotRepository.findActiveByCompanyId(companyId, page, pageSize);
        String companyName = companyRepository.ofIdentity(companyId).map(c -> c.name().toString()).orElse("Unknown");
        java.util.List<PilotDTO> dtos = new java.util.ArrayList<>();
        for (Pilot p : pilots) {
            dtos.add(PilotDTOMapper.toDTO(p, companyName, modelRepository));
        }
        return dtos;
    }
}
