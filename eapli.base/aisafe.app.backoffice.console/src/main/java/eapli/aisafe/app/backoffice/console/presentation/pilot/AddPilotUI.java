package eapli.aisafe.app.backoffice.console.presentation.pilot;

import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.pilotmanagement.application.AddPilotController;
import eapli.aisafe.pilotmanagement.application.dto.AircraftModelDTO;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;
import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTOMapper;
import eapli.aisafe.usermanagement.application.dto.UserRegistrationDTOMapper;
import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * User Interface for registering a new Pilot.
 */
public class AddPilotUI extends AbstractUI {

    private final AddPilotController controller;

    public AddPilotUI() {
        this.controller = new AddPilotController();
    }

    @Override
    protected boolean doShow() {
        try {
            System.out.println("\n--- Register a New Pilot ---");

            final String username = Console.readNonEmptyLine("Username:", "Please provide a username.");
            final String password = Console.readNonEmptyLine("Password:", "Please provide a password.");
            final String firstName = Console.readNonEmptyLine("First Name:", "Please provide a first name.");
            final String lastName = Console.readNonEmptyLine("Last Name:", "Please provide a last name.");

            String email = "";
            while (true) {
                email = Console.readNonEmptyLine("E-Mail (must end with @aisafe.com):", "Please provide an email.");
                if (email.endsWith("@aisafe.com")) {
                    break;
                }
                System.out.println("Error: Email must strictly end with @aisafe.com. Please try again.");
            }

            final String phone = Console.readNonEmptyLine("Phone number (e.g. +351912345678):", "Please provide a phone number.");
            
            final LocalDate securityClearanceDate = readClearanceDate();
            final List<SkillAssessmentDTO> skillAssessments = readSkillAssessments();

            // 1. Gather aircraft model certifications
            final Set<Long> selectedModelIds = new HashSet<>();
            final List<AircraftModelDTO> availableModels = new ArrayList<>();
            controller.availableAircraftModels().forEach(availableModels::add);

            if (availableModels.isEmpty()) {
                System.out.println("No Aircraft Models registered in the system. Operation aborted.");
                return false;
            }

            System.out.println("\nSelect Aircraft Model Certifications (at least one is required):");
            boolean selecting = true;
            while (selecting && !availableModels.isEmpty()) {
                final SelectWidget<AircraftModelDTO> selector = new SelectWidget<>("--- Available Aircraft Models ---", availableModels);
                selector.show();
                final AircraftModelDTO selected = selector.selectedElement();
                
                if (selected == null) {
                    if (selectedModelIds.isEmpty()) {
                        System.out.println("Error: You must select at least one Aircraft Model certification.");
                    } else {
                        selecting = false;
                    }
                } else {
                    availableModels.remove(selected);
                    selectedModelIds.add(selected.id);
                    System.out.println("Added certification for: " + selected.modelName);
                }
            }

            // 2. Submit to controller
            final UserRegistryDTO dto = UserRegistrationDTOMapper.toDTO(
                    username,
                    password,
                    firstName,
                    lastName,
                    email,
                    phone,
                    AiSafeRoles.PILOT,
                    skillAssessments,
                    securityClearanceDate);

            controller.addPilot(dto, selectedModelIds);

            System.out.println("\nSuccess: Pilot successfully registered and added to the company's roster!");
            return true;

        } catch (final IntegrityViolationException | ConcurrencyException e) {
            System.out.println("\n[ERROR] A user with that username or email already exists in the system.");
        } catch (final IllegalArgumentException | IllegalStateException e) {
            System.out.println("\n[ERROR] Unable to register pilot: " + e.getMessage());
        } catch (final Exception e) {
            System.out.println("\n[FATAL ERROR] An unexpected error occurred: " + e.getMessage());
        }

        return false;
    }

    private LocalDate readClearanceDate() {
        while (true) {
            final String rawDate = Console.readLine("Security clearance date (yyyy-MM-dd):");
            try {
                final LocalDate parsed = LocalDate.parse(rawDate);
                if (parsed.isBefore(LocalDate.now())) {
                    System.out.println("Security clearance date cannot be in the past. Please enter today or a future date.");
                    continue;
                }
                return parsed;
            } catch (final DateTimeParseException e) {
                System.out.println("Invalid date format. Please use yyyy-MM-dd.");
            }
        }
    }

    private List<SkillAssessmentDTO> readSkillAssessments() {
        final int count = Console.readInteger("Number of skill assessments:");
        final List<SkillAssessmentDTO> skills = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            System.out.println("Skill assessment #" + (i + 1));
            final String skill = Console.readLine("Skill name:");
            final LocalDate lastRenewalDate = readSkillRenewalDate();
            skills.add(SkillAssessmentDTOMapper.toDTO(skill, lastRenewalDate));
        }

        return skills;
    }

    private LocalDate readSkillRenewalDate() {
        while (true) {
            final String rawDate = Console.readLine("Last renewal date (yyyy-MM-dd):");
            try {
                return LocalDate.parse(rawDate);
            } catch (final DateTimeParseException e) {
                System.out.println("Invalid date format. Please use yyyy-MM-dd.");
            }
        }
    }

    @Override
    public String headline() {
        return "Add a Pilot";
    }
}
