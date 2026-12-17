package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.registeraircraftmodel.DTO.EngineModelDTO;
import eapli.aisafe.registeraircraftmodel.DTO.ManufacturerDTO;
import eapli.aisafe.registeraircraftmodel.DTO.PhysicsDTO;
import eapli.aisafe.registeraircraftmodel.DTO.WeightCharacteristicsDTO;
import eapli.aisafe.registeraircraftmodel.application.RegisterAircraftModelController;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.presentation.console.AbstractUI;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class RegisterAircraftModelUI extends AbstractUI {

    private final RegisterAircraftModelController controller =
            new RegisterAircraftModelController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());
    private final Scanner scanner = new Scanner(System.in);


    @Override
    protected boolean doShow() {

        final List<ManufacturerDTO> manufacturerDTOS = controller.getAllManufacturers();
        if (manufacturerDTOS.isEmpty()) {
            System.out.println("No manufacturers available..");
            return false;
        }

        final ManufacturerDTO selectedManufacturer = chooseManufacturer(manufacturerDTOS);
        final List<EngineModelDTO> engineModelDTOS = controller.getAllEngineModelsOfManufacturer(selectedManufacturer.id);
        if (engineModelDTOS.isEmpty()) {
            System.out.println("No engine models available for the selected manufacturer.");
            return false;
        }

        final List<EngineModelDTO> selectedEngineModels = chooseEngineModels(engineModelDTOS);
        if (selectedEngineModels.isEmpty()) {
            System.out.println("No engine models were selected...");
            return false;
        }

        final String name = readRequiredText("Enter aircraft model name: ");
        final String type = readRequiredText("Enter aircraft model type: ");
        final WeightCharacteristicsDTO weightCharacteristicsDTO = readWeightCharacteristics();
        final PhysicsDTO physicsDTO = readPhysics();

        controller.createAircraftModel(
                selectedEngineModels,
                selectedManufacturer,
                physicsDTO,
                weightCharacteristicsDTO,
                name,
                type);

        System.out.println("Aircraft model registered successfully.");




        return false;
    }

    private ManufacturerDTO chooseManufacturer(final List<ManufacturerDTO> manufacturerDTOS) {
        while (true) {
            System.out.println("Available manufacturers:");
            for (int i = 0; i < manufacturerDTOS.size(); i++) {
                final ManufacturerDTO manufacturerDTO = manufacturerDTOS.get(i);
                System.out.printf("%d - %s | %s%n", i + 1, extractValue(manufacturerDTO, "id"), extractValue(manufacturerDTO, "name"));
            }

            System.out.print("Choose a manufacturer by ID: ");
            final String input = scanner.nextLine().trim();

            try {
                final int selectedIndex = Integer.parseInt(input) - 1;
                if (selectedIndex >= 0 && selectedIndex < manufacturerDTOS.size()) {
                    return manufacturerDTOS.get(selectedIndex);
                }
            } catch (final NumberFormatException ignored) {

            }

            System.out.println("Invalid option. Please try again.");
        }
    }

    private String extractValue(final ManufacturerDTO manufacturerDTO, final String expectedProperty) {
        final String[] candidateNames;
        if ("id".equalsIgnoreCase(expectedProperty)) {
            candidateNames = new String[] {"getId", "id", "getManufacturerId", "manufacturerId"};
        } else {
            candidateNames = new String[] {"getName", "name", "getManufacturerName", "manufacturerName"};
        }

        for (final String candidateName : candidateNames) {
            try {
                final Method method = manufacturerDTO.getClass().getMethod(candidateName);
                final Object value = method.invoke(manufacturerDTO);
                if (value != null) {
                    return value.toString();
                }
            } catch (final ReflectiveOperationException ignored) {
                // Try the next candidate.
            }
        }

        for (final Field field : manufacturerDTO.getClass().getDeclaredFields()) {
            if (field.getName().equalsIgnoreCase(expectedProperty)
                    || field.getName().equalsIgnoreCase("manufacturer" + expectedProperty)
                    || field.getName().equalsIgnoreCase("manufacturer" + capitalize(expectedProperty))) {
                try {
                    field.setAccessible(true);
                    final Object value = field.get(manufacturerDTO);
                    if (value != null) {
                        return value.toString();
                    }
                } catch (final IllegalAccessException ignored) {
                    // Fall through to the default value.
                }
            }
        }

        return expectedProperty;
    }

    private List<EngineModelDTO> chooseEngineModels(final List<EngineModelDTO> engineModelDTOS) {
        final List<EngineModelDTO> availableEngineModels = new ArrayList<>(engineModelDTOS);
        final List<EngineModelDTO> selectedEngineModels = new ArrayList<>();

        while (!availableEngineModels.isEmpty()) {
            System.out.println("Available engine models:");
            for (int i = 0; i < availableEngineModels.size(); i++) {
                final EngineModelDTO engineModelDTO = availableEngineModels.get(i);
                System.out.printf("%d - %s | %s%n", i + 1, extractValue(engineModelDTO, "id"), extractValue(engineModelDTO, "name"));
            }

            System.out.print("Choose an engine model by ID (or -1 to finish): ");
            final String input = scanner.nextLine().trim();

            if ("-1".equals(input)) {
                break;
            }

            try {
                final int selectedIndex = Integer.parseInt(input) - 1;
                if (selectedIndex >= 0 && selectedIndex < availableEngineModels.size()) {
                    final EngineModelDTO selectedEngineModel = availableEngineModels.remove(selectedIndex);
                    selectedEngineModels.add(selectedEngineModel);
                    System.out.printf("Selected engine model: %s | %s%n",
                            extractValue(selectedEngineModel, "id"),
                            extractValue(selectedEngineModel, "name"));
                    continue;
                }
            } catch (final NumberFormatException ignored) {
            }

            System.out.println("Invalid option. Please try again.");
        }

        return selectedEngineModels;
    }

    private String readRequiredText(final String prompt) {
        while (true) {
            System.out.print(prompt);
            final String value = scanner.nextLine().trim();
            if (!value.isBlank()) {
                return value;
            }
            System.out.println("Value cannot be blank. Please try again.");
        }
    }

    private double readPositiveDouble(final String prompt) {
        while (true) {
            System.out.print(prompt);
            final String input = scanner.nextLine().trim();

            try {
                final double value = Double.parseDouble(input);
                if (Double.isFinite(value) && value > 0) {
                    return value;
                }
            } catch (final NumberFormatException ignored) {
            }

            System.out.println("Please enter a valid positive number.");
        }
    }

    private int readNonNegativeInt(final String prompt) {
        while (true) {
            System.out.print(prompt);
            final String input = scanner.nextLine().trim();

            try {
                final int value = Integer.parseInt(input);
                if (value >= 0) {
                    return value;
                }
            } catch (final NumberFormatException ignored) {
            }

            System.out.println("Please enter a valid non-negative integer.");
        }
    }

    private WeightCharacteristicsDTO readWeightCharacteristics() {
        System.out.println("Enter weight characteristics:");
        return new WeightCharacteristicsDTO(
                readPositiveDouble("- Drag coefficient: "),
                readPositiveDouble("- Lift coefficient: "),
                readPositiveDouble("- Wing area: "),
                readPositiveDouble("- Aspect ratio: "),
                readPositiveDouble("- Service ceiling: "),
                readPositiveDouble("- Cruise speed: "),
                readRequiredText("- Motorization type: ")
        );
    }

    private PhysicsDTO readPhysics() {
        System.out.println("Enter physics:");
        return new PhysicsDTO(
                readPositiveDouble("- Empty weight: "),
                readPositiveDouble("- Max take-off weight: "),
                readPositiveDouble("- Max zero fuel weight: "),
                readPositiveDouble("- Max fuel capacity: "),
                readNonNegativeInt("- Max passenger capacity: ")
        );
    }

    private String extractValue(final EngineModelDTO engineModelDTO, final String expectedProperty) {
        final String[] candidateNames;
        if ("id".equalsIgnoreCase(expectedProperty)) {
            candidateNames = new String[] {"getId", "id", "getEngineModelId", "engineModelId"};
        } else {
            candidateNames = new String[] {"getName", "name", "getEngineModelName", "engineModelName"};
        }

        for (final String candidateName : candidateNames) {
            try {
                final Method method = engineModelDTO.getClass().getMethod(candidateName);
                final Object value = method.invoke(engineModelDTO);
                if (value != null) {
                    return value.toString();
                }
            } catch (final ReflectiveOperationException ignored) {
                // Try the next candidate.
            }
        }

        for (final Field field : engineModelDTO.getClass().getDeclaredFields()) {
            if (field.getName().equalsIgnoreCase(expectedProperty)
                    || field.getName().equalsIgnoreCase("engineModel" + expectedProperty)
                    || field.getName().equalsIgnoreCase("engineModel" + capitalize(expectedProperty))) {
                try {
                    field.setAccessible(true);
                    final Object value = field.get(engineModelDTO);
                    if (value != null) {
                        return value.toString();
                    }
                } catch (final IllegalAccessException ignored) {
                    // Fall through to the default value.
                }
            }
        }

        return expectedProperty;
    }

    private String capitalize(final String text) {
        if (text == null || text.isBlank()) {
            return text;
        }
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    @Override
    public String headline() {
        return "Register Aircraft Model";
    }


}

