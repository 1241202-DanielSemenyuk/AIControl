package eapli.aisafe.userprofilemanagement.domain.valueobjects;

import java.time.LocalDate;

import eapli.aisafe.util.TextNormalizer;
import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.*;

/**
 * Entity that captures user skill assessment metadata.
 * Promoted from Embeddable to Entity to allow nested ElementCollections.
 */
public class SkillAssessment implements ValueObject {

    private static final int INTERVAL_IN_YEARS = 5;


    private String skill;
    @Temporal(TemporalType.DATE)
    private LocalDate nextRenewalDate;

    @Temporal(TemporalType.DATE)
    private LocalDate lastRenewalDate;

    protected SkillAssessment() {
        // for ORM
    }

    public SkillAssessment(final String skill, final LocalDate lastRenewalDate) {
        if (TextNormalizer.trim(skill) == null || TextNormalizer.trim(skill).isEmpty()) {
            throw new IllegalArgumentException("Skill cannot be null or empty");
        }

        validateLastRenewalDate(lastRenewalDate);

        this.skill = TextNormalizer.trim(skill);
        this.nextRenewalDate = lastRenewalDate.plusYears(INTERVAL_IN_YEARS);
        this.lastRenewalDate = lastRenewalDate;
    }

    public String skill() {
        return this.skill;
    }

    public LocalDate nextRenewalDate() {
        return this.nextRenewalDate;
    }

    public LocalDate lastRenewalDate() {
        return lastRenewalDate;
    }

    @Override
    public String toString() {
        return this.skill;
    }

    private void validateLastRenewalDate(final LocalDate lastRenewalDate) {
        if (lastRenewalDate == null) {
            throw new IllegalArgumentException("Last renewal date cannot be null");
        }
        if (!lastRenewalDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Last renewal date must be in the past");
        }
    }
}
