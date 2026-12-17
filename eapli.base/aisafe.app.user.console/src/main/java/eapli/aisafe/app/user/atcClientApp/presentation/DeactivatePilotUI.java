package eapli.aisafe.app.user.atcClientApp.presentation;

import eapli.aisafe.app.user.atcClientApp.application.ATCProxyPilotController;
import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import java.util.List;

/**
 * UI for US077 — Deactivate/Remove a Pilot.
 */
@SuppressWarnings("squid:S106")
public class DeactivatePilotUI extends AbstractUI {

    private final ATCProxyPilotController controller;

    public DeactivatePilotUI(final ATCProxyPilotController controller) {
        this.controller = controller;
    }

    @Override
    protected boolean doShow() {
        System.out.println("Fetching active pilots roster...");
        final List<String> activePilots = controller.getActivePilots();

        if (activePilots.isEmpty()) {
            System.out.println("No active pilots found in your company's roster.");
            return true;
        }

        if (ATCClient.isErrorResponse(activePilots.get(0))) {
            System.err.println(activePilots.get(0));
            return true;
        }

        System.out.println("\nActive Pilots:");
        System.out.printf("%-4s | %-35s | %-15s%n", "NUM", "EMAIL", "COMPANY");
        System.out.println("-".repeat(60));

        for (int i = 0; i < activePilots.size(); i++) {
            String line = activePilots.get(i);
            String[] parts = line.split(",");
            if (parts.length >= 2) {
                System.out.printf("%-4d | %-35s | %-15s%n", i + 1, parts[0], parts[1]);
            }
        }
        System.out.println("-".repeat(60));

        int option = Console.readInteger("Select pilot to deactivate (1-" + activePilots.size() + ", 0 to cancel):");
        if (option <= 0 || option > activePilots.size()) {
            System.out.println("Deactivation cancelled.");
            return true;
        }

        String selectedLine = activePilots.get(option - 1);
        String selectedEmail = selectedLine.split(",")[0];

        System.out.println("Deactivating pilot " + selectedEmail + "...");
        String response = controller.deactivatePilot(selectedEmail);

        System.out.println(response);
        return true;
    }

    @Override
    public String headline() {
        return "Deactivate/Remove Pilot";
    }
}
