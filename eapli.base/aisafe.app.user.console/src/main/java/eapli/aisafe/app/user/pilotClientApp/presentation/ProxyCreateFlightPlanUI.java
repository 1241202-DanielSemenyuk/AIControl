package eapli.aisafe.app.user.pilotClientApp.presentation;

import eapli.aisafe.app.user.pilotClientApp.application.PilotProxyFlightController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.List;
import eapli.aisafe.app.user.pilotClientApp.DTO.RouteScheduleDTO;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public class ProxyCreateFlightPlanUI extends AbstractUI {

    private final PilotProxyFlightController theController;

    public ProxyCreateFlightPlanUI(PilotProxyFlightController controller) {
        this.theController = controller;
    }

    @Override
    protected boolean doShow() {
        System.out.println("--- Register a Flight Plan ---");

        final String designator = Console.readLine("Flight Designator:");

        try {
            Optional<String> existingFlight = theController.checkFlight(designator);

            if (existingFlight.isPresent()) {
                System.out.println("Flight " + designator + " already exists. Adding a new flight plan to this flight.");
            } else {
                System.out.println("Flight " + designator + " does not exist. A new flight will be created.");
                final String routeCode = Console.readLine("Route Code:");
                final String aircraftReg = Console.readLine("Aircraft Registration:");

                theController.createFlight(designator, routeCode, aircraftReg);
                System.out.println("Flight created successfully on server!");
            }

            System.out.println("\nAvailable Route Schedules:");
            List<RouteScheduleDTO> schedules = theController.getRouteSchedules(designator);
            if (schedules.isEmpty()) {
                System.out.println("No schedules available for this route.");
            } else {
                for (RouteScheduleDTO s : schedules) {
                    System.out.println("- " + s.description);
                }
            }

            LocalDateTime selectedDateTime = null;
            while (selectedDateTime == null) {
                try {
                    String dateStr = Console.readLine("Enter Departure Date and Time (yyyy-MM-dd'T'HH:mm):");
                    selectedDateTime = LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
                } catch (DateTimeParseException e) {
                    System.out.println("Invalid format. Please use yyyy-MM-dd'T'HH:mm (e.g. 2026-05-14T09:00).");
                }
            }

            System.out.println("Enter DSL Content (type END on a new line to finish):");
            StringBuilder dslContent = new StringBuilder();
            while (true) {
                StringBuilder lineBuilder = new StringBuilder();
                int c = -1;
                try {
                    while ((c = System.in.read()) != -1) {
                        if (c == '\n') break;
                        if (c != '\r') lineBuilder.append((char) c);
                    }
                } catch (java.io.IOException e) {
                    break;
                }
                String line = lineBuilder.toString();
                if ("END".equalsIgnoreCase(line.trim()) || (c == -1 && line.isEmpty())) {
                    break;
                }
                dslContent.append(line).append("\n");
            }

            System.out.println("\nSelect Flight Plan Content Type:");
            String[] types = theController.getFlightPlanTypes();
            int i = 1;
            for (String t : types) {
                System.out.println(i + ". " + t);
                i++;
            }
            int typeChoice = Console.readInteger("Select Type (1-" + (i - 1) + "): ");
            String selectedType = types[typeChoice - 1];

            theController.createFlightPlan(designator, selectedDateTime, selectedType, dslContent.toString().trim());
            System.out.println("Flight Plan remotely created and saved successfully!");

        } catch (final Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Create Flight Plan";
    }
}
