package eapli.aisafe.usermanagement.application.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO used as a stable application boundary for user registration input.
 */
public class UserRegistryDTO {

    private final String username;
    private final String password;
    private final String firstName;
    private final String lastName;
    private final String email;
    private final String role;
    private final String phone;
    private final List<SkillAssessmentDTO> skillAssessments;
    private final LocalDate securityClearanceDate;

    public UserRegistryDTO(final String username, final String password,
            final String firstName, final String lastName, final String email,
            final String role, final String phone,
            final List<SkillAssessmentDTO> skillAssessments, final LocalDate securityClearanceDate) {
        this.username = username;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("User registration requires exactly one role");
        }
        this.role = role.trim();
        this.phone = phone;
        this.skillAssessments = skillAssessments == null ? List.of() : List.copyOf(skillAssessments);
        this.securityClearanceDate = securityClearanceDate;
    }

    public String username() {
        return username;
    }

    public String password() {
        return password;
    }

    public String firstName() {
        return firstName;
    }

    public String lastName() {
        return lastName;
    }

    public String email() {
        return email;
    }

    public String role() {
        return role;
    }

    public String phone() {
        return phone;
    }

    public List<SkillAssessmentDTO> skillAssessments() {
        return skillAssessments;
    }

    public LocalDate securityClearanceDate() {
        return securityClearanceDate;
    }
}
