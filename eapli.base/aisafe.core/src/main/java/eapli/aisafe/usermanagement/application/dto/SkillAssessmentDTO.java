package eapli.aisafe.usermanagement.application.dto;

import java.io.Serializable;
import java.time.LocalDate;
public class SkillAssessmentDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String skill;
    private final LocalDate lastRenewalDate;

    public SkillAssessmentDTO(final String skill, final LocalDate lastRenewalDate) {
        this.skill = skill;
        this.lastRenewalDate = lastRenewalDate;
    }

    public String skill() {
        return skill;
    }

    public LocalDate lastRenewalDate() {
        return lastRenewalDate;
    }
}
