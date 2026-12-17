package eapli.aisafe.app.common.console.presentation.authz;

import eapli.aisafe.aircraft.DTO.AircraftDTO;
import eapli.aisafe.aircraft.application.ListFleetController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.ArrayList;
import java.util.List;

/**
 * User Interface for listing an Air Transport Company's fleet.
 * <p>
 * This class prompts the user for filtering options (by model, maker, capacity, age, or no filter)
 * and displays the results in a formatted console table. It delegates all business and data
 * retrieval logic to the {@link ListFleetController}.
 * </p>
 */
public class ListFleetUI extends AbstractUI {

    private final ListFleetController controller = new ListFleetController();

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
                    String makerForModel = Console.readLine("Enter Maker Name:");
                    String modelName = Console.readLine("Enter Model Name:");
                    result = controller.listFleetByModel(makerForModel, modelName);
                    break;
                case 3:
                    String makerName = Console.readLine("Enter Maker Name:");
                    result = controller.listFleetByMaker(makerName);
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
                List<AircraftDTO> list = new ArrayList<>();
                result.forEach(list::add);
                
                if (list.isEmpty()) {
                    System.out.println("\nNo aircrafts found matching the criteria.\n");
                } else {
                    System.out.println("\n--- Fleet Results ---");
                    System.out.printf("%-15s %-20s %-15s %-15s %-10s %-10s\n", "Registration", "Maker", "Model", "Capacity", "Age", "Status");
                    for (AircraftDTO dto : list) {
                        System.out.printf("%-15s %-20s %-15s %-15s %-10s %-10s\n", 
                                dto.aircraftRegistration, dto.makerName, dto.modelName, 
                                dto.cabinConfiguration, dto.age, dto.operationalStatus);
                    }
                    System.out.println("---------------------\n");
                }
            }
        } catch (Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
        }

        return true;
    }

    @Override
    public String headline() {
        return "List Fleet";
    }
}
