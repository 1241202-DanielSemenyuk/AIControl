package eapli.aisafe.app.user.atcClientApp.presentation;

import eapli.aisafe.app.user.atcClientApp.DTO.PilotProxyDTO;
import eapli.aisafe.app.user.atcClientApp.application.ATCProxyPilotController;
import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;
import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTOMapper;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AddPilotUI extends AbstractUI {
    private final ATCProxyPilotController controller;

    public AddPilotUI(ATCProxyPilotController controller) {
        this.controller = controller;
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

            final String securityClearanceDate = readClearanceDate();
            final List<SkillAssessmentDTO> skillAssessments = readSkillAssessments();

            // 1. Gather aircraft model certifications
            final Set<String> selectedModelIds = new HashSet<>();
            final List<String> modelStrings = controller.getAircraftModels();
            if (modelStrings == null || modelStrings.isEmpty()) {
                System.out.println("No Aircraft Models registered in the system. Operation aborted.");
                return false;
            }

            final List<AircraftModelItem> availableModels = new ArrayList<>();
            for (String s : modelStrings) {
                String[] parts = s.split(",");
                availableModels.add(new AircraftModelItem(parts[0], parts[1]));
            }

            System.out.println("\nSelect Aircraft Model Certifications (at least one is required):");
            boolean selecting = true;
            while (selecting && !availableModels.isEmpty()) {
                final SelectWidget<AircraftModelItem> selector = new SelectWidget<>("--- Available Aircraft Models ---", availableModels);
                selector.show();
                final AircraftModelItem selected = selector.selectedElement();

                if (selected == null) {
                    if (selectedModelIds.isEmpty()) {
                        System.out.println("Error: You must select at least one Aircraft Model certification.");
                    } else {
                        selecting = false;
                    }
                } else {
                    availableModels.remove(selected);
                    selectedModelIds.add(selected.id);
                    System.out.println("Added certification for: " + selected.name);
                }
            }

            // 2. Submit to controller
            PilotProxyDTO pilotProxyDTO = new PilotProxyDTO(username, password, firstName, lastName,
                    email, phone, securityClearanceDate, selectedModelIds.toArray(new String[0]), skillAssessments.toArray(new SkillAssessmentDTO[0]));
            String result = controller.addPilot(pilotProxyDTO);
            System.out.println(result);

            return true;

        } catch (Exception e) {
            System.out.println("\nError: " + e.getMessage());
        }

        return false;
    }

    private String readClearanceDate() {
        while (true) {
            final String rawDate = Console.readLine("Security clearance date (yyyy-MM-dd):");
            try {
                final LocalDate parsed = LocalDate.parse(rawDate);
                if (parsed.isBefore(LocalDate.now())) {
                    System.out.println("Security clearance date cannot be in the past. Please enter today or a future date.");
                    continue;
                }
                return rawDate;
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

    private static class AircraftModelItem {
        final String id;
        final String name;

        AircraftModelItem(String id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
