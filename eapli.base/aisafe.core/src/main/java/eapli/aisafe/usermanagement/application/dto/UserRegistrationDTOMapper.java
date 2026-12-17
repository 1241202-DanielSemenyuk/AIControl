package eapli.aisafe.usermanagement.application.dto;

import eapli.framework.infrastructure.authz.domain.model.Role;

import java.time.LocalDate;
import java.util.List;

public final class UserRegistrationDTOMapper {

    private UserRegistrationDTOMapper() {
    }

    public static UserRegistryDTO toDTO(final String username, final String password, final String firstName, final String lastName,
                                            final String email, final String phoneNumber, final Role role, List<SkillAssessmentDTO> skillAssessmentDTOS,
                                            LocalDate securityClearanceDate) {

        return new UserRegistryDTO(
               username,
                password,
                firstName,
                lastName,
                email,
                role.toString(),
                phoneNumber,
                skillAssessmentDTOS,
                securityClearanceDate
        );
    }
}
