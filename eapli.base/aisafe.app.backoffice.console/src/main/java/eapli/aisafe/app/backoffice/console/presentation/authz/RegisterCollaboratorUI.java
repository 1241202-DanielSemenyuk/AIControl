package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.aisafe.aircontrolareamanagement.DTO.CoordinateInputDTO;
import eapli.aisafe.aircontrolareamanagement.application.RegisterAirControlAreaController;
import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.airtransportcompany.DTO.AirTransportCompanyDTO;
import eapli.aisafe.airtransportcompany.application.AirTransportCompanyController;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.registercollaborator.application.RegisterCollaboratorController;
import eapli.aisafe.registercollaborator.domain.CollaboratorType;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.aisafe.usermanagement.application.SystemUserRegistrationService;
import eapli.aisafe.usermanagement.application.UserRegistrationService;
import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;
import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTOMapper;
import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import eapli.aisafe.usermanagement.application.dto.UserRegistrationDTOMapper;
import eapli.aisafe.usermanagement.application.policies.UserPolicyFactory;
import eapli.aisafe.userprofilemanagement.domain.UserProfile;
import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.pubsub.impl.inprocess.service.InProcessPubSub;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RegisterCollaboratorUI extends AbstractUI {

    private final RegisterCollaboratorController controller;

    public RegisterCollaboratorUI() {
        this(buildUserRegistrationService());
    }

    RegisterCollaboratorUI(final UserRegistrationService userRegistrationService) {
        this.controller = new RegisterCollaboratorController(
                AuthzRegistry.authorizationService(),
                PersistenceContext.repositories(),
                userRegistrationService);
    }

    private static UserRegistrationService buildUserRegistrationService() {
        final UserPolicyFactory policyFactory = new UserPolicyFactory(PersistenceContext.repositories().aisafeDomains());
        final SystemUserRegistrationService systemRegistrationService = new SystemUserRegistrationService(
                policyFactory,
                AuthzRegistry.userService(),
                PersistenceContext.repositories().users());
        return new UserRegistrationService(systemRegistrationService, InProcessPubSub.publisher());
    }

    private final AirTransportCompanyController ATCController =
            new AirTransportCompanyController(AuthzRegistry.authorizationService(),
                PersistenceContext.repositories());

    private final RegisterAirControlAreaController registerAirControlAreaController =
            new RegisterAirControlAreaController(AuthzRegistry.authorizationService(),
            PersistenceContext.repositories());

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

        SystemUser createdSysUser = null;

        try {
            createdSysUser = controller.registerSystemUser(dto);
        } catch (final IntegrityViolationException | ConcurrencyException e) {
            System.out.println("That username is already in use.");
        } catch (final IllegalArgumentException e) {
            System.out.println("Unable to register user: " + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
            e.printStackTrace(System.out);
        } catch (IllegalStateException e) {
            System.out.println("User is already active: " + e.getMessage());
            e.printStackTrace(System.out);
        } catch (final Exception e) {
            System.out.println("Unexpected error while registering user: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            e.printStackTrace(System.out);
        }

        if (createdSysUser == null) {
            System.out.println("Collaborator registration aborted because the system user could not be created.");
            return false;
        }

        // The user profile is created asynchronously by an event handler. Wait a short
        // amount of time for the background processing to create the profile before
        // giving up to avoid a race condition where the UI checks too early.
        Optional<UserProfile> userProfileOpt = Optional.empty();
        final int maxAttempts = 25; // ~5 seconds total (25 * 200ms)
        final long delayMs = 200L;
        int attempts = 0;
        while (attempts < maxAttempts) {
            userProfileOpt = controller.getUserProfile(createdSysUser);
            if (userProfileOpt.isPresent()) {
                break;
            }
            try {
                Thread.sleep(delayMs);
            } catch (final InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            }
            attempts++;
        }

        if (userProfileOpt.isEmpty()) {
            System.out.println("Collaborator registration aborted because the user profile could not be found after waiting for background processing. Please check the logs.");
            return false;
        }

        final UserProfile userProfile = userProfileOpt.get();

        // Derive the collaborator type from the role that was already chosen.
        CollaboratorType collaboratorType = roleToCollaboratorType(selectedRole);

        if (collaboratorType == CollaboratorType.FLIGHT_CONTROL) {
            final AirControlArea aca = chooseAirControlArea();
            if (aca == null) {
                return false;
            }

            try {
                return controller.registerCollaborator(collaboratorType, userProfile, aca);
            } catch (final Exception e) {
                System.out.println("\nError registering collaborator: " + e.getMessage());
                e.printStackTrace(System.out);
                return false;
            }

        } else if (collaboratorType == CollaboratorType.ATC_COLLABORATOR) {

            final AirTransportCompany atc = chooseAirTransportCompany();
            if (atc == null) {
                return false;
            }

            try {
                return controller.registerCollaborator(collaboratorType, userProfile, atc);
            } catch (final Exception e) {
                System.out.println("\nError registering collaborator: " + e.getMessage());
                e.printStackTrace(System.out);
                return false;
            }

        }

        return false;
    }

    private LocalDate readClearanceDate() {
        // Keep parsing loop close to the UI so service layer only receives typed values.
        while (true) {
            final String rawDate = Console.readLine("Security clearance date (yyyy-MM-dd)");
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
        final int count = Console.readInteger("Number of skill assessments");
        final List<SkillAssessmentDTO> skills = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            System.out.println("Skill assessment #" + (i + 1));
            final String skill = Console.readLine("Skill");
            final LocalDate lastRenewalDate = readSkillRenewalDate();
            skills.add(SkillAssessmentDTOMapper.toDTO(skill, lastRenewalDate));
        }

        return skills;
    }

    private LocalDate readSkillRenewalDate() {
        while (true) {
            final String rawDate = Console.readLine("Last renewal date (yyyy-MM-dd)");
            try {
                return LocalDate.parse(rawDate);
            } catch (final DateTimeParseException e) {
                System.out.println("Invalid date format. Please use yyyy-MM-dd.");
            }
        }
    }

    private AirControlArea chooseAirControlArea() {
        while (true) {
            System.out.println("\nAir Control Area options:");
            System.out.println("1. Choose an existing Air Control Area");
            System.out.println("2. Create a new Air Control Area");
            System.out.println("0. Cancel");

            final int option = Console.readInteger("Select an option");
            switch (option) {
                case 1:
                    final AirControlArea existingArea = selectExistingAirControlArea();
                    if (existingArea != null) {
                        return existingArea;
                    }
                    break;
                case 2:
                    return createAirControlArea();
                case 0:
                    return null;
                default:
                    System.out.println("Invalid option. Please choose 0, 1, or 2.");
            }
        }
    }

    private AirControlArea selectExistingAirControlArea() {
        final List<AirControlArea> areas = new ArrayList<>();
        registerAirControlAreaController.availableAirControlAreas().forEach(areas::add);

        if (areas.isEmpty()) {
            System.out.println("No Air Control Areas exist yet. A new one will be created.");
            return createAirControlArea();
        }

        System.out.println("\n--- Existing Air Control Areas ---");
        for (int i = 0; i < areas.size(); i++) {
            final AirControlArea area = areas.get(i);
            System.out.printf("%d. ID=%s | Coordinates=%s | Lat[%s..%s] Lon[%s..%s] Elev[%s..%s]%n",
                    i + 1,
                    area.identity(),
                    area.boundaries().obtainCoordinateList(),
                    area.boundaries().minLatitude(),
                    area.boundaries().maxLatitude(),
                    area.boundaries().minLongitude(),
                    area.boundaries().maxLongitude(),
                    area.boundaries().minElevation(),
                    area.boundaries().maxElevation());
        }

        final int option = Console.readInteger("Select air control area number (0 to cancel):");
        if (option <= 0 || option > areas.size()) {
            return null;
        }

        return areas.get(option - 1);
    }

    private AirControlArea createAirControlArea() {
        final List<CoordinateInputDTO> coordinates = new ArrayList<>();

        System.out.println("Please enter the coordinates for the new Air Control Area boundaries.");
        System.out.println("An area typically requires at least 4 coordinates to define a closed perimeter.");

        int count = 1;
        while (true) {
            System.out.printf("\nCoordinate #%d:%n", count);
            final double lat = Console.readDouble("Latitude: ");
            final double lon = Console.readDouble("Longitude: ");
            final int ele = 1; // Default value since ACAs do not require elevation info.

            coordinates.add(new CoordinateInputDTO(lat, lon, ele));

            if (coordinates.size() < 4) {
                System.out.printf("Need %d more coordinates to reach minimum of 4.%n", 4 - coordinates.size());
            } else if (!Console.readBoolean("Add another coordinate? (y/n)")) {
                break;
            }
            count++;
        }

        try {
            final AirControlArea aca = registerAirControlAreaController.registerAirControlAreaForCollaborator(coordinates);
            if (aca != null) {
                System.out.println("\nAir Control Area successfully registered.");
                return aca;
            }

            System.out.println("\nError: The area could not be registered. It might overlap with an existing area.");
        } catch (final Exception e) {
            System.out.println("\nAn unexpected error occurred: " + e.getMessage());
            e.printStackTrace(System.out);
        }

        return null;
    }

    private AirTransportCompany chooseAirTransportCompany() {
        while (true) {
            System.out.println("\nAir Transport Company options:");
            System.out.println("1. Choose an existing Air Transport Company");
            System.out.println("2. Create a new Air Transport Company");
            System.out.println("0. Cancel");

            final int option = Console.readInteger("Select an option");
            switch (option) {
                case 1:
                    final AirTransportCompany existingCompany = selectExistingAirTransportCompany();
                    if (existingCompany != null) {
                        return existingCompany;
                    }
                    break;
                case 2:
                    return createAirTransportCompany();
                case 0:
                    return null;
                default:
                    System.out.println("Invalid option. Please choose 0, 1, or 2.");
            }
        }
    }

    private AirTransportCompany selectExistingAirTransportCompany() {
        final List<AirTransportCompany> companies = new ArrayList<>();
        ATCController.availableAirTransportCompanies().forEach(companies::add);

        if (companies.isEmpty()) {
            System.out.println("No Air Transport Companies exist yet. A new one will be created.");
            return createAirTransportCompany();
        }

        System.out.println("\n--- Existing Air Transport Companies ---");
        for (int i = 0; i < companies.size(); i++) {
            final AirTransportCompany company = companies.get(i);
            System.out.printf("%d. ID=%s | Name=%s | IATA=%s | ICAO=%s%n",
                    i + 1,
                    company.identity(),
                    company.name(),
                    company.iataCode(),
                    company.icaoCode());
        }

        final int option = Console.readInteger("Select air transport company number (0 to cancel):");
        if (option <= 0 || option > companies.size()) {
            return null;
        }

        return companies.get(option - 1);
    }

    private AirTransportCompany createAirTransportCompany() {
        System.out.println("Please enter the details for the new Air Transport Company.");

        final String name = Console.readLine("Company Name: ");
        final String iata = Console.readLine("IATA Code (2 characters): ");
        final String icao = Console.readLine("ICAO Code (3 characters): ");

        final AirTransportCompanyDTO atcdto = new AirTransportCompanyDTO(name, iata, icao);

        try {
            final AirTransportCompany atc = ATCController.registerAirTransportCompanyForCollaborator(atcdto);
            if (atc != null) {
                System.out.println("\nAir Transport Company successfully registered.");
                return atc;
            }

            System.out.println("\nError: The company could not be registered. It might already exist (Duplicate Name, IATA, or ICAO code).");
        } catch (final IllegalArgumentException e) {
            System.out.println("\nValidation Error: " + e.getMessage());
        } catch (final Exception e) {
            System.out.println("\nAn unexpected error occurred: " + e.getMessage());
            e.printStackTrace(System.out);
        }

        return null;
    }

    private Role selectSingleRole() {

        final Role[] roleTypes = AiSafeRoles.userValues();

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

    /**
     * Maps a user Role to a CollaboratorType.
     * Used to automatically derive the collaborator type without asking the user twice.
     *
     * @param role the chosen role
     * @return the corresponding collaborator type
     * @throws IllegalArgumentException if the role is not a collaborator-eligible role
     */
    private CollaboratorType roleToCollaboratorType(final Role role) {
        // Accept both legacy and current flight-control role constants for compatibility
        if (AiSafeRoles.FLIGHT_CONTROL_ENTITY.equals(role) || AiSafeRoles.FLIGHT_CONTROL_OPERATOR.equals(role)) {
            return CollaboratorType.FLIGHT_CONTROL;
        } else if (AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR.equals(role)) {
            return CollaboratorType.ATC_COLLABORATOR;
        } else {
            throw new IllegalArgumentException("Role " + role + " is not a valid collaborator role");
        }
    }


    @Override   
    public String headline() {
        return "Register Collaborator";
    }
}
