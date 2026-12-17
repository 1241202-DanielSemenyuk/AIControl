package eapli.aisafe.pilotmanagement.application.dto;

import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import eapli.aisafe.registeraircraftmodel.domain.ModelName;
import eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository;
import eapli.framework.general.domain.model.EmailAddress;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.*;

public class PilotDTOMapperTest {

    private static final String EMAIL = "pilot@company.com";
    private static final Long COMPANY_ID = 100L;
    private static final Set<Long> CERTIFICATIONS = Set.of(1L, 2L);

    @Test
    public void ensureMappingSinglePilotToDTOWorks() {
        // Arrange
        Pilot pilot = new Pilot(EmailAddress.valueOf(EMAIL), COMPANY_ID, CERTIFICATIONS);

        // Act
        PilotDTO dto = PilotDTOMapper.toDTO(pilot);

        // Assert — raw identifiers transferred; name fields are null/empty (documented contract)
        Assertions.assertNotNull(dto);
        Assertions.assertEquals(EMAIL, dto.email());
        Assertions.assertEquals(COMPANY_ID, dto.companyId());
        Assertions.assertNull(dto.companyName(), "companyName must be null in the simple overload");
        Assertions.assertEquals(CERTIFICATIONS.size(), dto.certifiedAircraftModelIds().size());
        Assertions.assertTrue(dto.certifiedAircraftModelIds().containsAll(CERTIFICATIONS));
    }

    @Test
    public void ensureMappingEnrichedPilotToDTOResolvesNames() {
        // Arrange
        Pilot pilot = new Pilot(EmailAddress.valueOf(EMAIL), COMPANY_ID, CERTIFICATIONS);
        AirCraftModelRepository modelRepoMock = mock(AirCraftModelRepository.class);
        AircraftModel modelMock = mock(AircraftModel.class);
        ModelName modelNameMock = mock(ModelName.class);
        when(modelNameMock.value()).thenReturn("Boeing 737");
        when(modelMock.modelName()).thenReturn(modelNameMock);
        when(modelRepoMock.findAllByIds(CERTIFICATIONS)).thenReturn(List.of(modelMock));

        // Act
        PilotDTO dto = PilotDTOMapper.toDTO(pilot, "TAP", modelRepoMock);

        // Assert
        Assertions.assertEquals(EMAIL, dto.email());
        Assertions.assertEquals("TAP", dto.companyName());
        Assertions.assertTrue(dto.certifiedModelNames().contains("Boeing 737"));
    }

    @Test
    public void ensureBatchMappingPilotsToDTOsWorks() {
        // Arrange
        Pilot pilot1 = new Pilot(EmailAddress.valueOf("p1@comp.com"), COMPANY_ID, CERTIFICATIONS);
        Pilot pilot2 = new Pilot(EmailAddress.valueOf("p2@comp.com"), COMPANY_ID, Set.of(3L));
        List<Pilot> pilots = List.of(pilot1, pilot2);

        // Act
        Iterable<PilotDTO> dtos = PilotDTOMapper.toDTOs(pilots);

        // Assert
        Assertions.assertNotNull(dtos);
        Iterator<PilotDTO> it = dtos.iterator();

        Assertions.assertTrue(it.hasNext());
        PilotDTO dto1 = it.next();
        Assertions.assertEquals("p1@comp.com", dto1.email());

        Assertions.assertTrue(it.hasNext());
        PilotDTO dto2 = it.next();
        Assertions.assertEquals("p2@comp.com", dto2.email());

        Assertions.assertFalse(it.hasNext());
    }

    @Test
    public void ensureMappingEmptyCollectionReturnsEmptyIterable() {
        // Arrange
        List<Pilot> emptyList = Collections.emptyList();

        // Act
        Iterable<PilotDTO> dtos = PilotDTOMapper.toDTOs(emptyList);

        // Assert
        Assertions.assertNotNull(dtos);
        Assertions.assertFalse(dtos.iterator().hasNext());
    }

    @Test
    public void ensureMappingNullPilotThrowsException() {
        // Arrange
        Pilot nullPilot = null;

        // Act & Assert
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            PilotDTOMapper.toDTO(nullPilot);
        });
    }

    @Test
    public void ensureBatchMappingNullIterableThrowsException() {
        // Arrange
        Iterable<Pilot> nullIterable = null;

        // Act & Assert
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            PilotDTOMapper.toDTOs(nullIterable);
        });
    }
}
