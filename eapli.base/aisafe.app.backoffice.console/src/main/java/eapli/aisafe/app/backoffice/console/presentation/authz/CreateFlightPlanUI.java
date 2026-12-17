package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.aisafe.flight.application.CreateFlightPlanController;
import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flightRoute.domain.Schedule;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import eapli.aisafe.flight.domain.FlightPlanContent;

public class CreateFlightPlanUI extends AbstractUI {

    private final CreateFlightPlanController theController = new CreateFlightPlanController(
            AuthzRegistry.authorizationService(), PersistenceContext.repositories());

    @Override
    protected boolean doShow() {
        System.out.println("--- Register a Flight Plan ---");

        final String designator = Console.readLine("Flight Designator:");

        try {
            Optional<Flight> existingFlight = Optional.empty();
            try {
                existingFlight = theController.getFlight(designator);
            } catch (Exception e) {
                // Silenced error, proceed to create new flight
            }

            try {
                if (existingFlight.isPresent()) {
                    System.out.println(
                            "Flight " + designator + " already exists. Adding a new flight plan to this flight.");
                } else {
                    System.out.println("Flight " + designator + " does not exist. A new flight will be created.");
                    final String routeCode = Console.readLine("Route Code:");
                    final String aircraftReg = Console.readLine("Aircraft Registration:");

                    theController.createFlight(designator, routeCode, aircraftReg);
                    System.out.println("Flight created successfully!");
                }

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }

            System.out.println("\nAvailable Route Schedules:");
            Iterable<Schedule> schedules = theController.getRouteSchedules(designator);
            if (!schedules.iterator().hasNext()) {
                System.out.println("No schedules available for this route.");
            } else {
                for (Schedule s : schedules) {
                    if (s.isCharter()) {
                        System.out.println("- Date: " + s.specificDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " at " + s.time());
                    } else {
                        System.out.println("- Every " + s.weekDay() + " at " + s.time());
                    }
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
            Iterable<FlightPlanContent.Type> types = theController.getFlightPlanTypes();
            int i = 1;
            FlightPlanContent.Type[] typesArray = new FlightPlanContent.Type[10];
            for (FlightPlanContent.Type t : types) {
                System.out.println(i + ". " + t);
                typesArray[i - 1] = t;
                i++;
            }
            int typeChoice = Console.readInteger("Select Type (1-" + (i - 1) + "): ");
            FlightPlanContent.Type selectedType = typesArray[typeChoice - 1];

            theController.createFlightPlan(designator, selectedDateTime, dslContent.toString().trim(), selectedType);
            System.out.println("Flight Plan created and saved successfully!");

        } catch (final IllegalArgumentException e) {
            System.out.println("Validation error: " + e.getMessage());
        } catch (final Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Create Flight Plan";
    }
}
