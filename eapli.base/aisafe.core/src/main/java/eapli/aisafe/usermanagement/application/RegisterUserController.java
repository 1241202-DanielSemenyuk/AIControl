/*
 * Copyright (c) 2013-2024 the original author or authors.
 *
 * MIT License
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
 * associated documentation files (the "Software"), to deal in the Software without restriction,
 * including without limitation the rights to use, copy, modify, merge, publish, distribute,
 * sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or
 * substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT
 * NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package eapli.aisafe.usermanagement.application;

import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;
import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import eapli.aisafe.usermanagement.application.policies.UserPolicyFactory;
import eapli.aisafe.util.TextNormalizer;

import java.time.LocalDate;
import java.util.List;

import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.pubsub.impl.inprocess.service.InProcessPubSub;
import eapli.framework.validations.Preconditions;

/**
 * Controller for handling User Registration (US031).
 * Orchestrates the registration flow, validating inputs and delegating 
 * identity and profile creation to the appropriate services.
 *
 * Created by nuno on 21/03/16.
 */
@UseCaseController
public class RegisterUserController {

    private static final Role AUTHORIZED_ROLE = AiSafeRoles.ADMIN;

    private final AuthorizationService authz;
    private final UserRegistrationService userRegistrationService;

    /**
     * Default constructor for RegisterUserController.
     * Initializes the controller with default authorization and user registration services.
     */
    public RegisterUserController() {
        this(AuthzRegistry.authorizationService(), new UserRegistrationService(
                new SystemUserRegistrationService(
                        new UserPolicyFactory(PersistenceContext.repositories().aisafeDomains()),
                        AuthzRegistry.userService(),
                        PersistenceContext.repositories().users()),
                InProcessPubSub.publisher()));
    }

    public RegisterUserController(final AuthorizationService authz,
            final UserRegistrationService userRegistrationService) {
        this.authz = authz;
        this.userRegistrationService = userRegistrationService;
    }

    /**
     * Get existing RoleTypes available to the user.
     *
     * @return a list of RoleTypes
     */
    public Role[] getRoleTypes() {
        return AiSafeRoles.nonUserValues();
    }

    /**
     * Registers a new user with the given details by creating a SystemUser and
     * triggering a profile creation event.
     *
     * @param username the username
     * @param password the password
     * @param firstName the user's first name
     * @param lastName the user's last name
     * @param email the user's email address
     * @param role the user's role
     * @param phone the user's phone number
     * @param skillAssessments the user's skill assessments
     * @param securityClearanceDate the user's security clearance date
     * @return the registered SystemUser
     */
    public SystemUser addUser(final String username, final String password, final String firstName,
            final String lastName, final String email, final Role role,
            final String phone, final List<SkillAssessmentDTO> skillAssessments,
            final LocalDate securityClearanceDate) {

        final UserRegistryDTO registrationDTO = createUserRegistrationDTO(username, password, firstName, lastName,
                email, role, phone, skillAssessments, securityClearanceDate);

        return addUser(registrationDTO);
    }

    /**
     * Registers a new user based on a provided Registration DTO.
     * Validates authorization and ensures data is correct before delegating registration.
     *
     * @param registrationDTO the data transfer object containing user registration details
     * @return the registered SystemUser
     */
    public SystemUser addUser(final UserRegistryDTO registrationDTO) {
        authz.ensureAuthenticatedUserHasAnyOf(AUTHORIZED_ROLE);

        validateData(registrationDTO.username(), registrationDTO.password(), registrationDTO.firstName(), registrationDTO.lastName(), registrationDTO.email(),
                registrationDTO.role(), registrationDTO.phone(), registrationDTO.skillAssessments(), registrationDTO.securityClearanceDate());


        return userRegistrationService.registerUser(registrationDTO);
    }

    private void validateData(final String username, final String password, final String firstName,
            final String lastName, final String email, final String role,
            final String phone, final List<SkillAssessmentDTO> skillAssessments,
            final LocalDate securityClearanceDate) {

        Preconditions.nonNull(username, "Username cannot be null");
        Preconditions.nonNull(password, "Password cannot be null");
        Preconditions.nonNull(firstName, "First name cannot be null");
        Preconditions.nonNull(lastName, "Last name cannot be null");
        Preconditions.nonNull(email, "Email cannot be null");
        Preconditions.nonNull(role, "Role cannot be null");
        Preconditions.nonNull(phone,  "Phone number cannot be null");
        Preconditions.nonNull(skillAssessments,  "Skill assessments cannot be null");
        Preconditions.nonNull(securityClearanceDate, "Security clearance date cannot be null");

        Preconditions.nonEmpty(username, "Username cannot be null or empty.");
        Preconditions.nonEmpty(password, "Password cannot be null or empty.");
        Preconditions.nonEmpty(firstName, "First name cannot be null or empty.");
        Preconditions.nonEmpty(lastName, "Last name cannot be null or empty.");
        Preconditions.nonEmpty(email, "Email cannot be null or empty.");
        Preconditions.nonEmpty(phone, "Phone cannot be null or empty.");
    }

    private UserRegistryDTO createUserRegistrationDTO(final String username, final String password,
            final String firstName,
            final String lastName, final String email, final Role role,
            final String phone, final List<SkillAssessmentDTO> skillAssessments,
            final LocalDate securityClearanceDate) {

        return new UserRegistryDTO(
                normalizeUsernameOrEmail(username),
                normalizeInput(password),
                normalizeInput(firstName),
                normalizeInput(lastName),
                normalizeUsernameOrEmail(email),
                role.toString(),
                normalizeInput(phone),
                skillAssessments,
                securityClearanceDate);

    }

    private static String normalizeUsernameOrEmail(final String value) {
        return TextNormalizer.lowerTrim(value);
    }

    private static String normalizeInput(final String value) {
        return TextNormalizer.trim(value);
    }
}
