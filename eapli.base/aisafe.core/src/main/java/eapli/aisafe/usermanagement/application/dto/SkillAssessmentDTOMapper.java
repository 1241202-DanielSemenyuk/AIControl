package eapli.aisafe.usermanagement.application.dto;

import java.time.LocalDate;

public final class SkillAssessmentDTOMapper {

    public static SkillAssessmentDTO toDTO(final String skill, final LocalDate lastRenewalDate) {
        return new SkillAssessmentDTO(skill, lastRenewalDate);
    }
}
