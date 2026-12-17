package eapli.aisafe.app.user.atcClientApp.presentation;

import eapli.aisafe.app.user.atcClientApp.application.ATCProxyPilotController;
import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import java.util.List;


/**
 * UI for US076 — List Pilots Roster.
 */
@SuppressWarnings("squid:S106")
public class ListPilotsRosterUI extends AbstractUI {

    private static final int DEFAULT_PAGE_SIZE = 10;

    private final ATCProxyPilotController controller;

    public ListPilotsRosterUI(final ATCProxyPilotController controller) {
        this.controller = controller;
    }

    @Override
    protected boolean doShow() {
        int pageSize = Console.readInteger("How many pilots per page? (0 = default " + DEFAULT_PAGE_SIZE + ")");
        if (pageSize <= 0) {
            pageSize = DEFAULT_PAGE_SIZE;
        }

        int page = 0;
        boolean hasMore = true;

        while (hasMore) {
            System.out.printf("%n--- Active Pilots (Page %d) ---%n", page + 1);
            System.out.printf("%-35s | %-15s | %-30s%n", "EMAIL", "COMPANY", "CERTIFICATIONS");
            System.out.println("-".repeat(85));

            final List<String> pilots = controller.listPilots(page, pageSize);

            int count = 0;
            for (final String pilotLine : pilots) {
                if (ATCClient.isErrorResponse(pilotLine)) {
                    System.err.println(pilotLine);
                    hasMore = false;
                    break;
                }
                String[] parts = pilotLine.split(",", 3);
                if (parts.length >= 2) {
                    String email = parts[0];
                    String company = parts[1];
                    String certs = parts.length > 2 ? parts[2] : "[]";
                    System.out.printf("%-35s | %-15s | %-30s%n", email, company, certs);
                    count++;
                }
            }

            if (count == 0) {
                if (page == 0) {
                    System.out.println("No active pilots found in your company's roster.");
                } else {
                    System.out.println("No more pilots to display.");
                }
                hasMore = false;
            } else {
                System.out.println("-".repeat(85));
                if (count < pageSize) {
                    // Fewer results than requested → last page reached
                    hasMore = false;
                } else {
                    final String answer = Console.readLine("Show next page? (Y/N)");
                    if (answer.equalsIgnoreCase("Y")) {
                        page++;
                    } else {
                        hasMore = false;
                    }
                }
            }
        }

        return true;
    }

    @Override
    public String headline() {
        return "List Pilots Roster";
    }
}
