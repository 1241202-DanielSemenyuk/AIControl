package eapli.aisafe.app.user.atcClientApp.presentation;

import eapli.aisafe.app.user.atcClientApp.application.ATCProxyAircraftController;
import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.ArrayList;
import java.util.List;

public class ListAircraftFleetUI extends AbstractUI {
    private final ATCProxyAircraftController controller;

    public ListAircraftFleetUI(ATCProxyAircraftController controller) {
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
        List<String> result = null;

        try {
            switch (option) {
                case 1:
                    result = controller.listAircraftFleet("ALL");
                    break;
                case 2:
                    String[] modelInfo = selectAircraftModel();
                    if (modelInfo != null) {
                        // modelInfo[1] is modelName, modelInfo[2] is manufacturerName
                        result = controller.listAircraftFleet("MODEL", modelInfo[2], modelInfo[1]);
                    } else {
                        System.out.println("Operation cancelled or no models available.");
                        return true;
                    }
                    break;
                case 3:
                    String[] manufacturerInfo = selectManufacturer();
                    if (manufacturerInfo != null) {
                        result = controller.listAircraftFleet("MAKER", manufacturerInfo[1]);
                    } else {
                        System.out.println("Operation cancelled or no manufacturers available.");
                        return true;
                    }
                    break;
                case 4:
                    int capacity = Console.readInteger("Enter Capacity (number of passengers):");
                    result = controller.listAircraftFleet("CAPACITY", String.valueOf(capacity));
                    break;
                case 5:
                    int age = Console.readInteger("Enter Age of Aircraft:");
                    result = controller.listAircraftFleet("AGE", String.valueOf(age));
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

    private String[] selectAircraftModel() {
        List<String> models = controller.getAircraftModels();
        if (models == null || models.isEmpty()) {
            return null;
        }

        System.out.println("\n--- Select Aircraft Model ---");
        List<String[]> list = new ArrayList<>();
        for (int i = 0; i < models.size(); i++) {
            String[] parts = models.get(i).split(",");
            list.add(parts);
            System.out.printf("%d. %s (Maker ID: %s)\n", i + 1, parts[1], parts[2]);
        }

        int option = Console.readInteger("Select model number (0 to cancel):");
        if (option <= 0 || option > list.size()) {
            return null;
        }
        return list.get(option - 1);
    }

    private String[] selectManufacturer() {
        List<String> manufacturers = controller.getManufacturers();
        if (manufacturers == null || manufacturers.isEmpty()) {
            return null;
        }

        System.out.println("\n--- Select Manufacturer ---");
        List<String[]> list = new ArrayList<>();
        for (int i = 0; i < manufacturers.size(); i++) {
            String[] parts = manufacturers.get(i).split(",");
            list.add(parts);
            System.out.printf("%d. %s\n", i + 1, parts[1]);
        }

        int option = Console.readInteger("Select manufacturer number (0 to cancel):");
        if (option <= 0 || option > list.size()) {
            return null;
        }
        return list.get(option - 1);
    }

    private void showResults(List<String> result) {
        if (result.isEmpty()) {
            System.out.println("\nNo aircrafts found matching the criteria.\n");
        } else if (ATCClient.isErrorResponse(result.get(0))) {
            System.out.println("\n" + result.get(0) + "\n");
        } else {
            System.out.println("\n--- Fleet Results -------------------------------------------------------------------------");
            System.out.printf("%-15s %-20s %-15s %-15s %-10s %-10s\n", "Registration", "Maker", "Model", "Capacity", "Age", "Status");
            for (String line : result) {
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    System.out.printf("%-15s %-20s %-15s %-15s %-10s %-10s\n",
                            parts[0], parts[3], parts[4],
                            parts[1], parts[5], parts[2]);
                }
            }
            System.out.println("-------------------------------------------------------------------------------------------\n");
        }
    }

    @Override
    public String headline() {
        return "List Fleet";
    }
}
