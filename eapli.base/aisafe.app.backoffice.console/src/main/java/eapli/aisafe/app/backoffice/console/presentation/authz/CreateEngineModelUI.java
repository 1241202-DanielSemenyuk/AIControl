package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.aisafe.enginemodelmanagement.application.CreateEngineModelController;
import eapli.aisafe.enginemodelmanagement.domain.EngineMotorizationType;
import eapli.aisafe.enginemodelmanagement.domain.FuelSpecification;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.aisafe.registeraircraftmodel.DTO.ManufacturerDTO;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CreateEngineModelUI extends AbstractUI {

    private final CreateEngineModelController controller;

    public CreateEngineModelUI() {
        this(new CreateEngineModelController(AuthzRegistry.authorizationService(), PersistenceContext.repositories()));
    }

    CreateEngineModelUI(final CreateEngineModelController controller) {
        this.controller = controller;
    }

    @Override
    protected boolean doShow() {
        System.out.println("Please enter the details for the new Engine Model.");

        final Set<String> availableManufacturerNames = new HashSet<>();
        final List<ManufacturerDTO> manufacturersToChoose = new ArrayList<>();
        final List<FuelSpecification> fuelsToChoose = new ArrayList<>();

        try {
            final Iterable<ManufacturerDTO> manufacturers = controller.getManufacturerDTOs();
            for (ManufacturerDTO m : manufacturers) {
                if (availableManufacturerNames.add(m.name)) {
                    manufacturersToChoose.add(m);
                }
            }

            if (availableManufacturerNames.isEmpty()) {
                System.out.println("No manufacturers available. Register manufacturers first.");
                return false;
            }
            for (FuelSpecification fuel : controller.getFuelSpecifications()) {
                fuelsToChoose.add(fuel);
            }
            if (fuelsToChoose.isEmpty()) {
                System.out.println("No fuels available. Bootstrap fuels first.");
                return false;
            }
        } catch (Exception e) {
            System.out.println("Could not list engine model options: " + e.getMessage());
            return false;
        }

        final String name = Console.readLine("Model name: ");
        printManufacturersInThreeColumns(manufacturersToChoose);
        final int selectedManufacturer = readManufacturerOption(manufacturersToChoose.size());
        final ManufacturerDTO manufacturer = manufacturersToChoose.get(selectedManufacturer - 1);
        final EngineMotorizationType type = readMotorizationType();
        final double power = Console.readDouble("Power (>0): ");
        printFuelsInThreeColumns(fuelsToChoose);
        final int selectedFuel = readOption("Choose fuel option: ", fuelsToChoose.size());
        final String fuel = fuelsToChoose.get(selectedFuel - 1).name();
        final double efficiency = Console.readDouble("Efficiency (>0): ");

        try {
            controller.createEngineModel(name, manufacturer.name, type, power, fuel, efficiency);
            System.out.println("\nEngine model successfully registered.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("\nValidation Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\nAn unexpected error occurred: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Register Engine Model";
    }

    private int readManufacturerOption(final int maxOption) {
        return readOption("Choose manufacturer option: ", maxOption);
    }

    private int readOption(final String prompt, final int maxOption) {
        while (true) {
            final int option = Console.readInteger(prompt);
            if (option >= 1 && option <= maxOption) {
                return option;
            }
            System.out.println("Invalid option. Choose a valid number from the table.");
        }
    }

    private void printManufacturersInThreeColumns(final List<ManufacturerDTO> manufacturers) {
        System.out.println("\n--- Available Manufacturers ---");
        final int columns = 3;
        final int colWidth = 32;

        for (int i = 0; i < manufacturers.size(); i++) {
            final String cell = String.format("[%d] %s", i + 1, manufacturers.get(i).name);
            System.out.printf("%-" + colWidth + "s", cell);

            if ((i + 1) % columns == 0 || i + 1 == manufacturers.size()) {
                System.out.println();
            }
        }
        System.out.println("-------------------------------\n");
    }

    private void printFuelsInThreeColumns(final List<FuelSpecification> fuels) {
        System.out.println("\n--- Available Fuels ---");
        final int columns = 3;
        final int colWidth = 20;

        for (int i = 0; i < fuels.size(); i++) {
            final String cell = String.format("[%d] %s", i + 1, fuels.get(i));
            System.out.printf("%-" + colWidth + "s", cell);

            if ((i + 1) % columns == 0 || i + 1 == fuels.size()) {
                System.out.println();
            }
        }
        System.out.println("-----------------------\n");
    }

    private EngineMotorizationType readMotorizationType() {
        final EngineMotorizationType[] types = EngineMotorizationType.values();
        System.out.println("\n--- Motorization Types ---");
        for (int i = 0; i < types.length; i++) {
            System.out.println("[" + (i + 1) + "] " + types[i].displayName());
        }
        System.out.println("--------------------------");

        while (true) {
            final int option = Console.readInteger("Choose motorization option: ");
            if (option >= 1 && option <= types.length) {
                return types[option - 1];
            }
            System.out.println("Invalid option.");
        }
    }
}
