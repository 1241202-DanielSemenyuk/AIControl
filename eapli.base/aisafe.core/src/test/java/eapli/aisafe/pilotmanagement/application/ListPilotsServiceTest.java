package eapli.aisafe.pilotmanagement.application;

import eapli.aisafe.pilotmanagement.application.dto.PilotDTO;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.aisafe.pilotmanagement.repositories.PilotRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.framework.general.domain.model.EmailAddress;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ListPilotsService}.
 *
 * <p>Verifies that pagination parameters are passed through unchanged from the caller
 * to the repository, that DTO assembly is correct, and that edge cases (empty result,
 * multiple pages) are handled gracefully.</p>
 */
public class ListPilotsServiceTest {

    private RepositoryFactory repoFactory;
    private PilotRepository pilotRepository;
    private eapli.aisafe.airtransportcompany.repositories.AirTransportCompanyRepository companyRepository;
    private eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository modelRepository;
    private ListPilotsService service;

    private Pilot pilot1;
    private final Long COMPANY_ID = 100L;
    private static final int PAGE = 0;
    private static final int PAGE_SIZE = 10;

    @BeforeEach
    public void setUp() {
        repoFactory = mock(RepositoryFactory.class);
        pilotRepository = mock(PilotRepository.class);
        companyRepository = mock(eapli.aisafe.airtransportcompany.repositories.AirTransportCompanyRepository.class);
        modelRepository = mock(eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository.class);

        when(repoFactory.pilots()).thenReturn(pilotRepository);
        when(repoFactory.airTransportCompanies()).thenReturn(companyRepository);
        when(repoFactory.aircraftModels()).thenReturn(modelRepository);

        service = new ListPilotsService(repoFactory);

        pilot1 = new Pilot(EmailAddress.valueOf("pilot1@comp.com"), COMPANY_ID, Set.of(1L, 2L));
    }

    @Test
    public void ensureActivePilotsReturnsMappedDTOsWithCorrectFields() {
        // Arrange
        when(pilotRepository.findActiveByCompanyId(COMPANY_ID, PAGE, PAGE_SIZE)).thenReturn(List.of(pilot1));

        eapli.aisafe.airtransportcompany.domain.AirTransportCompany company =
                mock(eapli.aisafe.airtransportcompany.domain.AirTransportCompany.class);
        eapli.aisafe.airtransportcompany.domain.CompanyName compName =
                mock(eapli.aisafe.airtransportcompany.domain.CompanyName.class);
        when(compName.toString()).thenReturn("TAP");
        when(company.name()).thenReturn(compName);
        when(companyRepository.ofIdentity(COMPANY_ID)).thenReturn(java.util.Optional.of(company));

        eapli.aisafe.registeraircraftmodel.domain.AircraftModel model =
                mock(eapli.aisafe.registeraircraftmodel.domain.AircraftModel.class);
        eapli.aisafe.registeraircraftmodel.domain.ModelName modelName =
                mock(eapli.aisafe.registeraircraftmodel.domain.ModelName.class);
        when(model.modelName()).thenReturn(modelName);
        when(modelName.value()).thenReturn("Boeing 737");
        when(modelRepository.findAllByIds(any())).thenReturn(List.of(model));

        // Act
        Iterable<PilotDTO> result = service.activePilotsOfCompany(COMPANY_ID, PAGE, PAGE_SIZE);

        // Assert
        verify(pilotRepository, times(1)).findActiveByCompanyId(COMPANY_ID, PAGE, PAGE_SIZE);
        Assertions.assertNotNull(result);

        Iterator<PilotDTO> iterator = result.iterator();
        Assertions.assertTrue(iterator.hasNext());
        PilotDTO dto = iterator.next();
        Assertions.assertEquals("pilot1@comp.com", dto.email());
        Assertions.assertEquals(COMPANY_ID, dto.companyId());
        Assertions.assertEquals("TAP", dto.companyName());
        Assertions.assertTrue(dto.certifiedModelNames().contains("Boeing 737"));
        Assertions.assertFalse(iterator.hasNext());
    }

    @Test
    public void ensureEmptyRepositoryResultHandledGracefully() {
        // Arrange
        when(pilotRepository.findActiveByCompanyId(COMPANY_ID, PAGE, PAGE_SIZE))
                .thenReturn(Collections.emptyList());

        // Act
        Iterable<PilotDTO> result = service.activePilotsOfCompany(COMPANY_ID, PAGE, PAGE_SIZE);

        // Assert
        verify(pilotRepository, times(1)).findActiveByCompanyId(COMPANY_ID, PAGE, PAGE_SIZE);
        Assertions.assertNotNull(result);
        Assertions.assertFalse(result.iterator().hasNext());
    }

    @Test
    public void ensurePaginationParametersArePassedThroughToRepository() {
        // Arrange — page 2 with size 5: verifies params are not swallowed by the service
        final int customPage = 2;
        final int customSize = 5;
        when(pilotRepository.findActiveByCompanyId(COMPANY_ID, customPage, customSize))
                .thenReturn(Collections.emptyList());

        // Act
        service.activePilotsOfCompany(COMPANY_ID, customPage, customSize);

        // Assert — exact params must reach the repository
        verify(pilotRepository, times(1)).findActiveByCompanyId(COMPANY_ID, customPage, customSize);
        verify(pilotRepository, never()).findActiveByCompanyId(COMPANY_ID, 0, 50);
    }
}
