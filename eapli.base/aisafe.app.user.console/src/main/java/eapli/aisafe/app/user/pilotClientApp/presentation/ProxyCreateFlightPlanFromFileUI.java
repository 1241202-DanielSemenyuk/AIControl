package eapli.aisafe.app.user.pilotClientApp.presentation;

import eapli.aisafe.app.user.pilotClientApp.application.PilotProxyFlightController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ProxyCreateFlightPlanFromFileUI extends AbstractUI {

    private final PilotProxyFlightController theController;

    public ProxyCreateFlightPlanFromFileUI(PilotProxyFlightController controller) {
        this.theController = controller;
    }

    @Override
    protected boolean doShow() {
        System.out.println("--- Create Flight Plan From File ---");

        final String aircraftRegistration = Console.readLine("Aircraft Registration:");
        final String filePathStr = Console.readLine("File Path:");

        try {
            Path filePath = Paths.get(filePathStr);
            String fileContent = Files.readString(filePath);

            System.out.println("\nSelect Flight Plan Content Type:");
            String[] types = theController.getFlightPlanTypes();
            int i = 1;
            for (String t : types) {
                System.out.println(i + ". " + t);
                i++;
            }
            int typeChoice = Console.readInteger("Select Type (1-" + (i - 1) + "): ");
            String selectedType = types[typeChoice - 1];

            theController.createFlightPlanFromFile(aircraftRegistration, selectedType, fileContent);
            System.out.println("Flight Plan created and saved successfully from file on server!");

        } catch (final Exception e) {
            System.out.println("An error occurred during import: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Create Flight Plan From File";
    }
}
