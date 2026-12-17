package eapli.aisafe.app.backoffice.console.presentation.collaborator;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.registercollaborator.application.ListCustomerCollaboratorsController;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.domain.FlightControlOperator;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;
import eapli.aisafe.registercollaborator.dto.CollaboratorDTO;

import java.util.ArrayList;
import java.util.List;

public class ListCustomerCollaboratorsUI extends AbstractUI {

    private final ListCustomerCollaboratorsController controller = new ListCustomerCollaboratorsController();

    @Override
    protected boolean doShow() {
        List<String> options = new ArrayList<>();
        options.add("Air Transport Company");
        options.add("Air Control Area");

        final SelectWidget<String> typeSelector = new SelectWidget<>("Select the Customer Type:", options);
        typeSelector.show();

        if (typeSelector.selectedOption() == 1) {
            return listCompanyCollaborators();
        } else if (typeSelector.selectedOption() == 2) {
            return listAreaCollaborators();
        }

        return false;
    }

    private boolean listCompanyCollaborators() {
        // 1. Obtain and list available companies
        final Iterable<AirTransportCompany> companies = controller.availableCompanies();

        if (!companies.iterator().hasNext()) {
            System.out.println("There are no Air Transport Companies registered in the system.");
            return false;
        }

        // 2. Show the SelectWidget for the operator to choose
        final SelectWidget<AirTransportCompany> selector = new SelectWidget<>("Select an Air Transport Company:", companies, new AirTransportCompanyPrinter());
        selector.show();
        final AirTransportCompany selectedCompany = selector.selectedElement();

        // 3. If a company was successfully chosen, ask for pagination parameters
        if (selectedCompany != null) {
            int limit = eapli.framework.io.util.Console.readInteger("How many records do you want to see per page?");
            if (limit <= 0) limit = 10; // Fallback de segurança

            int page = 0;
            boolean hasMore = true;
            final CollaboratorDTOPrinter printer = new CollaboratorDTOPrinter();

            // 4. Pagination loop
            while (hasMore) {
                System.out.printf("\n--- Active Collaborators (Page %d) ---\n", page + 1);
                // Delegação para o Controller usando Paginação e DTOs
                final Iterable<CollaboratorDTO> activeCollaborators = controller.activeCollaboratorsForCompany(selectedCompany, page, limit);

                if (!activeCollaborators.iterator().hasNext()) {
                    if (page == 0) {
                        System.out.println("No active collaborators found for the selected company.");
                    } else {
                        System.out.println("No more collaborators to display.");
                    }
                    hasMore = false;
                } else {
                    System.out.printf("%-25s | %-30s | %-20s\n", "Name", "Email", "Role");
                    System.out.println("--------------------------------------------------------------------------------");

                    int count = 0;
                    for (final CollaboratorDTO collabDTO : activeCollaborators) {
                        printer.visit(collabDTO);
                        count++;
                    }
                    System.out.println("--------------------------------------------------------------------------------\n");

                    if (count < limit) {
                        hasMore = false;
                    } else {
                        String answer = eapli.framework.io.util.Console.readLine("Do you want to see the next page? (Y/N)");
                        if (answer.equalsIgnoreCase("Y")) {
                            page++;
                        } else {
                            hasMore = false;
                        }
                    }
                }
            }
        }
        return true;
    }

    private boolean listAreaCollaborators() {
        final Iterable<AirControlArea> areas = controller.availableAirControlAreas();

        if (!areas.iterator().hasNext()) {
            System.out.println("There are no Air Control Areas registered in the system.");
            return false;
        }

        // Show the SelectWidget for the operator to choose an Air Control Area
        final SelectWidget<AirControlArea> selector = new SelectWidget<>("Select an Air Control Area:", areas, new AirControlAreaPrinter());
        selector.show();
        final AirControlArea selectedArea = selector.selectedElement();

        // If an area was selected, request pagination parameters and iterate pages
        if (selectedArea != null) {
            int limit = eapli.framework.io.util.Console.readInteger("How many records do you want to see per page?");
            if (limit <= 0) limit = 10;

            int page = 0;
            boolean hasMore = true;
            final CollaboratorDTOPrinter printer = new CollaboratorDTOPrinter();

            while (hasMore) {
                System.out.printf("\n--- Active Collaborators (Page %d) ---\n", page + 1);
                final Iterable<CollaboratorDTO> activeCollaborators = controller.activeCollaboratorsForArea(selectedArea, page, limit);

                if (!activeCollaborators.iterator().hasNext()) {
                    if (page == 0) {
                        System.out.println("No active collaborators found for the selected area.");
                    } else {
                        System.out.println("No more collaborators to display.");
                    }
                    hasMore = false;
                } else {
                    System.out.printf("%-25s | %-30s | %-20s\n", "Name", "Email", "Role");
                    System.out.println("--------------------------------------------------------------------------------");

                    int count = 0;
                    for (final CollaboratorDTO collabDTO : activeCollaborators) {
                        printer.visit(collabDTO);
                        count++;
                    }
                    System.out.println("--------------------------------------------------------------------------------\n");

                    if (count < limit) {
                        hasMore = false;
                    } else {
                        String answer = eapli.framework.io.util.Console.readLine("Do you want to see the next page? (Y/N)");
                        if (answer.equalsIgnoreCase("Y")) {
                            page++;
                        } else {
                            hasMore = false;
                        }
                    }
                }
            }
        }
        return true;
    }

    @Override
    public String headline() {
        return "List Customer's Active Collaborators";
    }
}