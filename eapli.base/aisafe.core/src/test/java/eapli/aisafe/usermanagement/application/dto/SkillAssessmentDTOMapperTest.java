package eapli.aisafe.usermanagement.application.dto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.time.LocalDate;

import org.junit.Test;

public class SkillAssessmentDTOMapperTest {

    @Test
    public void ensureToDTOMapsAllProvidedValues() {
        // Arrange
        final String skill = "IFR";
        final LocalDate renewalDate = LocalDate.now().minusDays(10);

        // Act
        final SkillAssessmentDTO dto = SkillAssessmentDTOMapper.toDTO(skill, renewalDate);

        // Assert
        assertNotNull(dto);
        assertEquals(skill, dto.skill());
        assertEquals(renewalDate, dto.lastRenewalDate());
    }

    @Test
    public void ensureToDTOAllowsNullLastRenewalDate() {
        // Arrange
        final String skill = "VFR";

        // Act
        final SkillAssessmentDTO dto = SkillAssessmentDTOMapper.toDTO(skill, null);

        // Assert
        assertNotNull(dto);
        assertEquals(skill, dto.skill());
        assertNull(dto.lastRenewalDate());
    }
}
