package eapli.aisafe.usermanagement.domain.events;

import java.time.LocalDate;
import java.util.List;

import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;
import eapli.framework.domain.events.DomainEvent;
import eapli.framework.domain.events.DomainEventBase;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;

/**
 * Domain event fired after framework identity registration succeeds.
 */
public class UserRegisteredEvent extends DomainEventBase implements DomainEvent {

    private static final long serialVersionUID = 1L;

    private final SystemUser systemUser;
    private final String phone;
    private final List<SkillAssessmentDTO> skillAssessments;
    private final LocalDate securityClearanceDate;

    public UserRegisteredEvent(final SystemUser systemUser, final String phone,
            final List<SkillAssessmentDTO> skillAssessments,
            final LocalDate securityClearanceDate) {
        this.systemUser = systemUser;
        this.phone = phone;
        this.skillAssessments = skillAssessments == null ? List.of() : List.copyOf(skillAssessments);
        this.securityClearanceDate = securityClearanceDate;
    }

    public SystemUser systemUser() {
        return this.systemUser;
    }


    public String phone() {
        return this.phone;
    }

    public List<SkillAssessmentDTO> skillAssessments() {
        return this.skillAssessments;
    }

    public LocalDate securityClearanceDate() {
        return this.securityClearanceDate;
    }
}
