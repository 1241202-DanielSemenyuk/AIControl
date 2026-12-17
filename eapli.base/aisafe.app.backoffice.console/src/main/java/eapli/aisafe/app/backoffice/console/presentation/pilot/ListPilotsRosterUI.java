package eapli.aisafe.app.backoffice.console.presentation.pilot;

import eapli.aisafe.pilotmanagement.application.ListPilotsController;
import eapli.aisafe.pilotmanagement.application.dto.PilotDTO;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

/**
 * UI for US076 — List Pilots Roster (backoffice console).
 *
 * <p>Extends {@link AbstractUI} and implements an interactive page-by-page
 * rendering loop following the US062 pattern. Pagination state (page, pageSize)
 * is owned by the UI layer so the controller and service remain stateless.</p>
 */
public class ListPilotsRosterUI extends AbstractUI {

    private static final int DEFAULT_PAGE_SIZE = 10;

    private final ListPilotsController controller = new ListPilotsController();

    @Override
    protected boolean doShow() {
        int pageSize = Console.readInteger("How many pilots per page? (0 = default " + DEFAULT_PAGE_SIZE + ")");
        if (pageSize <= 0) {
            pageSize = DEFAULT_PAGE_SIZE;
        }

        int page = 0;
        boolean hasMore = true;

        final PilotDTOPrinter printer = new PilotDTOPrinter();

        while (hasMore) {
            System.out.printf("%n--- Active Pilots (Page %d) ---%n", page + 1);
            System.out.printf("%-35s | %-15s | %-30s%n", "EMAIL", "COMPANY", "CERTIFICATIONS");
            System.out.println("-".repeat(85));

            final Iterable<PilotDTO> pilots = controller.allPilots(page, pageSize);

            int count = 0;
            for (final PilotDTO dto : pilots) {
                printer.visit(dto);
                count++;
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
