package eapli.aisafe.app.backoffice.console.presentation.pilot;

import eapli.aisafe.pilotmanagement.application.RemovePilotController;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * UI for US077 - Remove a Pilot.
 */
@SuppressWarnings("squid:S106")
public class RemovePilotUI extends AbstractUI {
    private static final Logger LOGGER = LoggerFactory.getLogger(RemovePilotUI.class);

    private final RemovePilotController theController = new RemovePilotController();

    @Override
    protected boolean doShow() {
        try {
            final Iterable<Pilot> activePilots = this.theController.activePilotsOfCompany();
            final List<Pilot> list = new ArrayList<>();

            if (!activePilots.iterator().hasNext()) {
                System.out.println("There are no active pilots in your company's roster.");
                return false;
            }

            int cont = 1;
            System.out.println("SELECT Pilot to deactivate\n");
            System.out.printf("%-6s%-30s%-10s%n", "Nº:", "Email / Profile ID", "Company ID");
            
            for (final Pilot pilot : activePilots) {
                list.add(pilot);
                System.out.printf("%-6d%-30s%-10s%n", cont, pilot.userProfileId().toString(), pilot.companyId());
                cont++;
            }

            final int option = Console.readInteger("\nEnter pilot nº to deactivate or 0 to finish ");
            if (option == 0) {
                System.out.println("No pilot selected.");
            } else if (option < 0 || option > list.size()) {
                System.out.println("Invalid option.");
            } else {
                final Pilot selectedPilot = list.get(option - 1);
                final String confirmation = Console.readLine("\nAre you sure you want to deactivate pilot " + selectedPilot.userProfileId() + "? (y/n) ");
                if ("y".equalsIgnoreCase(confirmation) || "yes".equalsIgnoreCase(confirmation)) {
                    this.theController.deactivatePilot(selectedPilot);
                    System.out.println("Pilot successfully made inactive in the company's roster.");
                } else {
                    System.out.println("Operation cancelled.");
                }
            }
        } catch (final IllegalStateException ex) {
            System.out.println("Operation failed: " + ex.getMessage());
        } catch (final Exception ex) {
            LOGGER.error("Error performing the operation", ex);
            System.out.println("Unfortunately there was an unexpected error in the application. Please try again and if the problem persists, contact your system administrator.");
        }
        return true;
    }

    @Override
    public String headline() {
        return "Remove Pilot from Roster";
    }
}
