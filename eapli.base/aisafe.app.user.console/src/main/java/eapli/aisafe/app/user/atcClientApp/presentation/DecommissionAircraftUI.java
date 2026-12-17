package eapli.aisafe.app.user.atcClientApp.presentation;

import eapli.aisafe.app.user.atcClientApp.application.ATCProxyAircraftController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.List;

public class DecommissionAircraftUI extends AbstractUI {
    private final ATCProxyAircraftController controller;

    public DecommissionAircraftUI(ATCProxyAircraftController controller) {
        this.controller = controller;
    }

    @Override
    protected boolean doShow() {
        final List<String> fleet = controller.listAircraftFleet("ALL");

        if (fleet == null || fleet.isEmpty()) {
            System.out.println("No aircrafts found!");
            return false;
        }

        int cont = 1;
        System.out.printf("%-6s%-20s%-15s%n", "Nº:", "Registration", "Status");
        for (String line : fleet) {
            String[] parts = line.split(",");
            if (parts.length >= 3) {
                System.out.printf("%-6d%-20s%-15s%n", cont++, parts[0], parts[2]);
            }
        }

        final int option = Console.readInteger("Select aircraft to decommission (0 to cancel): ");
        if (option > 0 && option <= fleet.size()) {
            String selectedLine = fleet.get(option - 1);
            String registration = selectedLine.split(",")[0];
            try {
                String result = controller.decommissionAircraft(registration);
                System.out.println(result);
            } catch (Exception e) {
                System.out.println("An error occurred: " + e.getMessage());
            }
        }

        return false;
    }

    @Override
    public String headline() {
        return "Decommission Aircraft";
    }
}
