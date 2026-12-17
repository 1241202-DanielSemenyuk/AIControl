package eapli.aisafe.userprofilemanagement.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;
import eapli.aisafe.userprofilemanagement.domain.valueobjects.SecurityClearanceDate;
import eapli.aisafe.userprofilemanagement.domain.valueobjects.SkillAssessment;
import eapli.aisafe.userprofilemanagement.domain.valueobjects.UserPhone;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

/**
 * Domain factory that centralizes profile creation and optional field mapping.
 */
public class UserProfileFactory {

    /**
     * Creates a new UserProfile.
     * Validates inputs, converts DTOs to domain value objects, and instantiates the profile.
     *
     * @param systemUser the framework-managed SystemUser
     * @param phone the user's phone number
     * @param skillAssessmentDTOs the user's skill assessments as DTOs
     * @param securityClearanceDate the user's security clearance date
     * @return the created UserProfile
     */
    public UserProfile create(final SystemUser systemUser, final String phone,
            final List<SkillAssessmentDTO> skillAssessmentDTOs,
            final LocalDate securityClearanceDate) {

        checkSystemUser(systemUser);
        checkSkills(skillAssessmentDTOs);


        final UserPhone userPhone = new UserPhone(phone);
        List<SkillAssessment>  skillAssessments = buildSkillAssessments(skillAssessmentDTOs);

        final SecurityClearanceDate clearance = new SecurityClearanceDate(securityClearanceDate);


        return UserProfile.create(systemUser, userPhone, skillAssessments, clearance);
    }

    private void checkSystemUser(final SystemUser systemUser){
        if (systemUser == null) {
            throw new IllegalArgumentException("System user cannot be null");
        }
    }

    private void checkSkills(final List<SkillAssessmentDTO> skillAssessmentDTOs){
        if (skillAssessmentDTOs == null) {
            throw new IllegalArgumentException("Skills list cannot be null");
        }
    }

    private List<SkillAssessment> buildSkillAssessments(final List<SkillAssessmentDTO> skillAssessmentDTOs){

        final List<SkillAssessment> skillAssessments = new ArrayList<>();
        for (final SkillAssessmentDTO skillAssessmentDTO : skillAssessmentDTOs) {
            skillAssessments.add(new SkillAssessment(
                    skillAssessmentDTO.skill(),
                    skillAssessmentDTO.lastRenewalDate()));
        }

        return skillAssessments;


    }
}
