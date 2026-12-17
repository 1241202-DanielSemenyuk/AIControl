/*
 * Copyright (c) 2013-2024 the original author or authors.
 *
 * MIT License
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package eapli.aisafe.app.backoffice.console.presentation.authz;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import eapli.aisafe.usermanagement.application.RegisterUserController;
import eapli.aisafe.usermanagement.application.SystemUserRegistrationService;
import eapli.aisafe.usermanagement.application.UserRegistrationService;
import eapli.aisafe.usermanagement.application.dto.*;
import eapli.aisafe.usermanagement.application.policies.UserPolicyFactory;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.pubsub.impl.inprocess.service.InProcessPubSub;
import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

/**
 * UI for adding a user to the application.
 *
 * Created by nuno on 22/03/16.
 */
public class RegisterUserUI extends AbstractUI {

    private final RegisterUserController theController;

    public RegisterUserUI() {
        this(buildController());
    }

    RegisterUserUI(final RegisterUserController controller) {
        this.theController = controller;
    }

    private static RegisterUserController buildController() {
        return getRegisterUserController();
    }

    static RegisterUserController getRegisterUserController() {
        final UserPolicyFactory policyFactory = new UserPolicyFactory(PersistenceContext.repositories().aisafeDomains());
        final SystemUserRegistrationService systemRegistrationService = new SystemUserRegistrationService(
                policyFactory,
                AuthzRegistry.userService(),
                PersistenceContext.repositories().users());
        final UserRegistrationService registrationService = new UserRegistrationService(
                systemRegistrationService,
                InProcessPubSub.publisher());
        return new RegisterUserController(AuthzRegistry.authorizationService(), registrationService);
    }

    @Override
    protected boolean doShow() {
        // Gather framework identity data first.
        final String username = Console.readLine("Username");
        final String password = Console.readLine("Password");
        final String firstName = Console.readLine("First Name");
        final String lastName = Console.readLine("Last Name");
        final String email = Console.readLine("E-Mail");

        // Gather business profile data used by US031 profile aggregate creation.
        final String phone = Console.readLine("Phone number (e.g. +351912345678)");
        final List<SkillAssessmentDTO> skillAssessments = readSkillAssessments();
        final LocalDate securityClearanceDate = readClearanceDate();

        // Exactly one role is selected according to the current business rule.
        final Role selectedRole = selectSingleRole();

        final UserRegistryDTO dto = UserRegistrationDTOMapper.toDTO(
                username,
                password,
                firstName,
                lastName,
                email,
                phone,
                selectedRole,
                skillAssessments,
                securityClearanceDate);

        try {
            this.theController.addUser(dto);
        } catch (final IntegrityViolationException | ConcurrencyException e) {
            System.out.println("That username is already in use.");
        } catch (final IllegalArgumentException e) {
            System.out.println("Unable to register user: " + e.getMessage());
        } catch (IllegalStateException e) {
            System.out.println("User is already active: " + e.getMessage());
        }

        return false;
    }

    private LocalDate readClearanceDate() {
        // Keep parsing loop close to the UI so service layer only receives typed values.
        while (true) {
            final String rawDate = Console.readLine("Security clearance date (yyyy-MM-dd)");
            try {
                return LocalDate.parse(rawDate);
            } catch (final DateTimeParseException e) {
                System.out.println("Invalid date format. Please use yyyy-MM-dd.");
            }
        }
    }

    private List<SkillAssessmentDTO> readSkillAssessments() {
        final int count = Console.readInteger("Number of skill assessments");
        final List<SkillAssessmentDTO> skills = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            System.out.println("Skill assessment #" + (i + 1));
            final String skill = Console.readLine("Skill");
            final LocalDate lastRenewalDate = readDate("Last renewal date (yyyy-MM-dd)");
            skills.add(SkillAssessmentDTOMapper.toDTO(skill, lastRenewalDate));
        }

        return skills;
    }

    private LocalDate readDate(final String prompt) {
        while (true) {
            final String rawDate = Console.readLine(prompt);
            try {
                return LocalDate.parse(rawDate);
            } catch (final DateTimeParseException e) {
                System.out.println("Invalid date format. Please use yyyy-MM-dd.");
            }
        }
    }

    private Role selectSingleRole() {
        final Role[] roleTypes = theController.getRoleTypes();

        while (true) {
            System.out.println("Select one role:");
            for (int i = 0; i < roleTypes.length; i++) {
                System.out.println((i + 1) + ". " + roleTypes[i]);
            }

            final int option = Console.readInteger("Role number");
            if (option >= 1 && option <= roleTypes.length) {
                return roleTypes[option - 1];
            }

            System.out.println("Invalid option. Please select exactly one valid role.");
        }
    }

    @Override
    public String headline() {
        return "Add User";
    }
}
