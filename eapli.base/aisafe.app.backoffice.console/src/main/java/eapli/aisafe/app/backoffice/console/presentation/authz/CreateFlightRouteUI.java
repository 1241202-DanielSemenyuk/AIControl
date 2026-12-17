package eapli.aisafe.app.backoffice.console.presentation.authz;
import eapli.aisafe.flightRoute.DTO.AirportDTO;
import eapli.aisafe.flightRoute.DTO.FlightRouteDTO;
import eapli.aisafe.flightRoute.application.CreateFlightRouteController;
import eapli.aisafe.flightRoute.domain.LoadType;
import eapli.aisafe.flightRoute.domain.RouteType;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;
import eapli.framework.visitor.Visitor;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * UI for creating a new Flight Route.
 */
public class CreateFlightRouteUI extends AbstractUI {

    private final CreateFlightRouteController controller =
            new CreateFlightRouteController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());

    @Override
    protected boolean doShow() {
        // 1. Ask for Route Type
        final List<String> routeTypes = new ArrayList<>();
        for (RouteType.Type type : RouteType.Type.values()) {
            routeTypes.add(type.name());
        }
        final SelectWidget<String> routeTypeSelector = new SelectWidget<>("Select Route Type:", routeTypes);
        routeTypeSelector.show();
        final String selectedRouteType = routeTypeSelector.selectedElement();
        if (selectedRouteType == null) return false;

        // 2. Load and Select Airports
        final List<AirportDTO> airports = this.controller.allAirports();
        if (airports.isEmpty()) {
            System.out.println("No airports available in the system.");
            return false;
        }

        final SelectWidget<AirportDTO> startAirportSelector = new SelectWidget<>("Select Start Airport:", airports, new AirportDTOPrinter());
        startAirportSelector.show();
        final AirportDTO startAirport = startAirportSelector.selectedElement();
        if (startAirport == null) return false;

        final SelectWidget<AirportDTO> endAirportSelector = new SelectWidget<>("Select End Airport:", airports, new AirportDTOPrinter());
        endAirportSelector.show();
        final AirportDTO endAirport = endAirportSelector.selectedElement();
        if (endAirport == null) return false;

        // 3. Request Dates and Load Type
        final Calendar activationDate = Console.readCalendar("Activation Date (DD-MM-YYYY): ");
        final Calendar deactivationDate = Console.readCalendar("Deactivation Date (DD-MM-YYYY): ");

        final List<String> loadTypes = new ArrayList<>();
        for (LoadType.Type type : LoadType.Type.values()) {
            loadTypes.add(type.name());
        }
        final SelectWidget<String> loadTypeSelector = new SelectWidget<>("Select Load Type:", loadTypes);
        loadTypeSelector.show();
        final String selectedLoadType = loadTypeSelector.selectedElement();
        if (selectedLoadType == null) return false;

        // 4. Handle Route Type specifics
        List<String> schedules = new ArrayList<>();
        if (selectedRouteType.equals(RouteType.Type.REGULAR.name())) {
            System.out.println("Provide weekly schedules. For each entry choose weekday and time. Enter 0 to finish.");
            while (true) {
                final String weekday = chooseWeekday();
                if (weekday == null) {
                    // user chose to finish
                    break;
                }

                final Integer hour = readInt("Hour (0-23): ");
                if (hour == null) break;
                final Integer minute = readInt("Minute (0-59): ");
                if (minute == null) break;

                schedules.add(weekday + " " + String.format("%02d:%02d", hour, minute));
            }
        } else if (selectedRouteType.equals(RouteType.Type.CHARTER.name())) {
            System.out.println("Provide the single flight schedule for the charter route.");
            final String weekday = chooseWeekday();
            if (weekday == null) {
                System.out.println("No weekday selected. Aborting.");
                return false;
            }
            final Integer hour = readInt("Hour (0-23): ");
            if (hour == null) return false;
            final Integer minute = readInt("Minute (0-59): ");
            if (minute == null) return false;
            schedules.add(weekday + " " + String.format("%02d:%02d", hour, minute));
        }

        final FlightRouteDTO dto = new FlightRouteDTO(startAirport.id, endAirport.id, 
                selectedLoadType, selectedRouteType, activationDate, deactivationDate, schedules);

        // 5. Similar Routes Verification
        try {
            boolean hasSimilar = this.controller.similarRoutesVerification(dto);
            if (hasSimilar) {
                System.out.println("Warning: Similar routes already exist.");
                if (!Console.readLine("Do you want to continue? (y/n)").equalsIgnoreCase("y")) {
                    return false;
                }
            }

            // 6. Create Flight Route
            final boolean success = this.controller.createFlightRoute(dto);
            if (success) {
                System.out.println("\nFlight Route successfully created.");
            } else {
                System.out.println("\nError: The flight route could not be created. It might be a duplicate.");
            }
        } catch (final Exception e) {
            System.out.println("\nAn unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public String headline() {
        return "Create Flight Route";
    }



    private String chooseWeekday() {
        System.out.println("Select weekday (enter number), or 0 to finish:");
        System.out.println("1) MONDAY");
        System.out.println("2) TUESDAY");
        System.out.println("3) WEDNESDAY");
        System.out.println("4) THURSDAY");
        System.out.println("5) FRIDAY");
        System.out.println("6) SATURDAY");
        System.out.println("7) SUNDAY");

        while (true) {
            final String line = Console.readLine("Choice [0-7]: ");
            if (line == null || line.trim().isEmpty()) {
                return null;
            }
            try {
                final int choice = Integer.parseInt(line.trim());
                switch (choice) {
                    case 0: return null;
                    case 1: return "MONDAY";
                    case 2: return "TUESDAY";
                    case 3: return "WEDNESDAY";
                    case 4: return "THURSDAY";
                    case 5: return "FRIDAY";
                    case 6: return "SATURDAY";
                    case 7: return "SUNDAY";
                    default:
                        System.out.println("Invalid choice. Please enter a number between 0 and 7.");
                }
            } catch (final NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number between 0 and 7.");
            }
        }
    }

    private Integer readInt(final String prompt) {
        while (true) {
            final String line = Console.readLine(prompt);
            if (line == null || line.trim().isEmpty()) {
                return null;
            }
            try {
                final int v = Integer.parseInt(line.trim());
                return v;
            } catch (final NumberFormatException e) {
                System.out.println("Invalid integer. Please try again.");
            }
        }
    }

    private static class AirportDTOPrinter implements Visitor<AirportDTO> {
        @Override
        public void visit(AirportDTO visitee) {
            System.out.printf("%s (ID: %d)", visitee.IATACode, visitee.id);
        }
    }
}
