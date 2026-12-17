package eapli.aisafe.app.user.atcClientApp.presentation;

import eapli.aisafe.app.user.atcClientApp.DTO.FlightRouteProxyDTO;
import eapli.aisafe.app.user.atcClientApp.application.ATCProxyFlightRouteController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;

import java.util.ArrayList;
import java.util.List;

public class CreateFlightRouteUI extends AbstractUI {
    private final ATCProxyFlightRouteController controller;

    public CreateFlightRouteUI(ATCProxyFlightRouteController controller) {
        this.controller = controller;
    }

    @Override
    protected boolean doShow() {

        final List<String> routeTypes = new ArrayList<>();
        routeTypes.add("CHARTER");
        routeTypes.add("REGULAR");
        
        final SelectWidget<String> routeTypeSelector = new SelectWidget<>("Select Route Type:", routeTypes);
        routeTypeSelector.show();
        final String selectedRouteType = routeTypeSelector.selectedElement();
        if (selectedRouteType == null) return false;


        final List<String> airportStrings = this.controller.getAirports();
        if (airportStrings == null || airportStrings.isEmpty()) {
            System.out.println("No airports available in the system.");
            return false;
        }
        
        final List<AirportItem> airports = new ArrayList<>();
        for (String s : airportStrings) {
            String[] parts = s.split(",");
            airports.add(new AirportItem(Long.parseLong(parts[0]), parts[1]));
        }

        final SelectWidget<AirportItem> startAirportSelector = new SelectWidget<>("Select Start Airport:", airports);
        startAirportSelector.show();
        final AirportItem startAirport = startAirportSelector.selectedElement();
        if (startAirport == null) return false;

        final SelectWidget<AirportItem> endAirportSelector = new SelectWidget<>("Select End Airport:", airports);
        endAirportSelector.show();
        final AirportItem endAirport = endAirportSelector.selectedElement();
        if (endAirport == null) return false;


        final String activationDate = Console.readNonEmptyLine("Activation Date (YYYY-MM-DD): ", "Activation date is required.");
        final String deactivationDate = Console.readNonEmptyLine("Deactivation Date (YYYY-MM-DD): ", "Deactivation date is required.");

        final List<String> loadTypes = new ArrayList<>();
        loadTypes.add("MIXED");
        loadTypes.add("PASSENGERS_ONLY");
        loadTypes.add("CARGO_ONLY");
        
        final SelectWidget<String> loadTypeSelector = new SelectWidget<>("Select Load Type:", loadTypes);
        loadTypeSelector.show();
        final String selectedLoadType = loadTypeSelector.selectedElement();
        if (selectedLoadType == null) return false;


        List<String> schedules = new ArrayList<>();
        if (selectedRouteType.equals("REGULAR")) {
            System.out.println("Provide weekly schedules. For each entry choose weekday and time. Enter 0 to finish.");
            while (true) {
                final String weekday = chooseWeekday();
                if (weekday == null) break;

                final Integer hour = readInt("Hour (0-23): ");
                if (hour == null) break;
                final Integer minute = readInt("Minute (0-59): ");
                if (minute == null) break;

                schedules.add(weekday + " " + String.format("%02d:%02d", hour, minute));
            }
        } else if (selectedRouteType.equals("CHARTER")) {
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


        FlightRouteProxyDTO dto = new FlightRouteProxyDTO(startAirport.id, endAirport.id, selectedLoadType, selectedRouteType, activationDate, deactivationDate, schedules.toArray(new String[0]));
        String result = this.controller.createFlightRoute(dto);
        System.out.println(result);

        return false;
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
            if (line == null || line.trim().isEmpty()) return null;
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
                    default: System.out.println("Invalid choice. Please enter a number between 0 and 7.");
                }
            } catch (final NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number between 0 and 7.");
            }
        }
    }

    private Integer readInt(final String prompt) {
        while (true) {
            final String line = Console.readLine(prompt);
            if (line == null || line.trim().isEmpty()) return null;
            try {
                return Integer.parseInt(line.trim());
            } catch (final NumberFormatException e) {
                System.out.println("Invalid integer. Please try again.");
            }
        }
    }

    @Override
    public String headline() {
        return "Create Flight Route";
    }

    private static class AirportItem {
        final Long id;
        final String iata;

        AirportItem(Long id, String iata) {
            this.id = id;
            this.iata = iata;
        }

        @Override
        public String toString() {
            return iata;
        }
    }
}
