package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.aisafe.aircraft.DTO.AircraftDTO;
import eapli.aisafe.aircraft.application.ListFleetController;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.registeraircraftmodel.DTO.AircraftModelDTO;
import eapli.aisafe.registeraircraftmodel.DTO.ManufacturerDTO;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.ArrayList;
import java.util.List;

public class ListFleetUI extends AbstractUI {

    private final ListFleetController controller;

    public ListFleetUI() {
        this(new ListFleetController(AuthzRegistry.authorizationService(), PersistenceContext.repositories()));
    }

    ListFleetUI(final ListFleetController controller) {
        this.controller = controller;
    }


    @Override
    protected boolean doShow() {
        System.out.println("1. List All Fleet");
        System.out.println("2. List Fleet by Model");
        System.out.println("3. List Fleet by Maker");
        System.out.println("4. List Fleet by Capacity");
        System.out.println("5. List Fleet by Age");
        System.out.println("0. Exit");

        int option = Console.readInteger("Select an option:");
        Iterable<AircraftDTO> result = null;

        try {
            switch (option) {
                case 1:
                    result = controller.listFleet();
                    break;
                case 2:
                    AircraftModelDTO selectedModel = selectAircraftModel();
                    if (selectedModel != null) {
                        result = controller.listFleetByModel(selectedModel);
                    } else {
                        System.out.println("Operation cancelled or no models available.");
                        return true;
                    }
                    break;
                case 3:
                    ManufacturerDTO selectedManufacturer = selectManufacturer();
                    if (selectedManufacturer != null) {
                        result = controller.listFleetByMaker(selectedManufacturer);
                    } else {
                        System.out.println("Operation cancelled or no manufacturers available.");
                        return true;
                    }
                    break;
                case 4:
                    int capacity = Console.readInteger("Enter Capacity (number of passengers):");
                    result = controller.listFleetByCapacity(capacity);
                    break;
                case 5:
                    int age = Console.readInteger("Enter Age of Aircraft:");
                    result = controller.listFleetByAge(age);
                    break;
                case 0:
                    return false;
                default:
                    System.out.println("Invalid option.");
                    return true;
            }

            if (result != null) {
                showResults(result);
            }
        } catch (Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
        }

        return true;
    }

    private AircraftModelDTO selectAircraftModel() {
        Iterable<AircraftModelDTO> models = controller.getAircraftModels();
        List<AircraftModelDTO> list = new ArrayList<>();
        models.forEach(list::add);

        if (list.isEmpty()) {
            return null;
        }

        System.out.println("\n--- Select Aircraft Model ---");
        for (int i = 0; i < list.size(); i++) {
            AircraftModelDTO dto = list.get(i);
            System.out.printf("%d. %s (Maker: %s)\n", i + 1, dto.modelName, dto.manufacturerName);
        }

        int option = Console.readInteger("Select model number (0 to cancel):");
        if (option <= 0 || option > list.size()) {
            return null;
        }
        return list.get(option - 1);
    }

    private ManufacturerDTO selectManufacturer() {
        Iterable<ManufacturerDTO> manufacturers = controller.getManufacturers();
        List<ManufacturerDTO> list = new ArrayList<>();
        manufacturers.forEach(list::add);

        if (list.isEmpty()) {
            return null;
        }

        System.out.println("\n--- Select Manufacturer ---");
        for (int i = 0; i < list.size(); i++) {
            ManufacturerDTO dto = list.get(i);
            System.out.printf("%d. %s\n", i + 1, dto.name);
        }

        int option = Console.readInteger("Select manufacturer number (0 to cancel):");
        if (option <= 0 || option > list.size()) {
            return null;
        }
        return list.get(option - 1);
    }

    private void showResults(Iterable<AircraftDTO> result) {
        List<AircraftDTO> list = new ArrayList<>();
        result.forEach(list::add);

        if (list.isEmpty()) {
            System.out.println("\nNo aircrafts found matching the criteria.\n");
        } else {
            System.out.println("\n--- Fleet Results -------------------------------------------------------------------------");
            System.out.printf("%-15s %-20s %-15s %-15s %-10s %-10s\n", "Registration", "Maker", "Model", "Capacity", "Age", "Status");
            for (AircraftDTO dto : list) {
                System.out.printf("%-15s %-20s %-15s %-15s %-10s %-10s\n",
                        dto.aircraftRegistration, dto.makerName, dto.modelName,
                        dto.cabinConfiguration, dto.age, dto.operationalStatus);
            }
            System.out.println("-------------------------------------------------------------------------------------------\n");
        }
    }

    @Override
    public String headline() {
        return "List Fleet";
    }
}
