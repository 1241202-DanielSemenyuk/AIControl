package eapli.aisafe.app.user.pilotClientApp.presentation;

import eapli.aisafe.app.user.pilotClientApp.application.PilotProxyFlightController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.List;
import eapli.aisafe.app.user.pilotClientApp.DTO.FlightDTO;
import eapli.aisafe.app.user.pilotClientApp.DTO.FlightPlanDTO;

public class ProxyTestFlightPlanUI extends AbstractUI {

    private final PilotProxyFlightController theController;

    public ProxyTestFlightPlanUI(PilotProxyFlightController controller) {
        this.theController = controller;
    }

    @Override
    protected boolean doShow() {
        System.out.println("--- Test/Validate Flight Plan ---");

        try {
            List<FlightDTO> flights = theController.getPendingFlights();
            if (flights.isEmpty()) {
                System.out.println("No pending flights found.");
                return false;
            }

            System.out.println("Select a Flight with pending flight plans:");
            for (int i = 0; i < flights.size(); i++) {
                System.out.println((i + 1) + ". " + flights.get(i).designator);
            }
            int flightChoice = Console.readInteger("Option: ");
            String selectedFlight = flights.get(flightChoice - 1).designator;

            List<FlightPlanDTO> plans = theController.getDraftFlightPlans(selectedFlight);
            if (plans.isEmpty()) {
                System.out.println("No draft flight plans found for this flight.");
                return false;
            }

            System.out.println("\nSelect a Flight Plan to test:");
            for (int i = 0; i < plans.size(); i++) {
                FlightPlanDTO p = plans.get(i);
                System.out.println((i + 1) + ". ID: " + p.id + " - State: " + p.state + " - Departure: " + p.departureTime);
            }
            int planChoice = Console.readInteger("Option: ");
            String selectedPlanId = plans.get(planChoice - 1).id;

            System.out.println("\nRunning validation and simulation on server...");

            String resultCsv = theController.testFlightPlan(selectedFlight, selectedPlanId);
            // Format: success|failureReason|breguetPassed|fuelConsumed|fuelRemaining|predictedFuelConsumed|totalDistance|totalTimeSeconds
            String[] result = resultCsv.split("\\|");
            boolean success = Boolean.parseBoolean(result[0]);
            String failureReason = result[1];
            boolean breguetPassed = Boolean.parseBoolean(result[2]);
            double fuelConsumed = Double.parseDouble(result[3]);
            double fuelRemaining = Double.parseDouble(result[4]);
            double predictedFuelConsumed = Double.parseDouble(result[5]);
            double totalDistance = Double.parseDouble(result[6]);
            long totalTimeSeconds = Long.parseLong(result[7]);

            System.out.println("\n--- Simulation Result ---");
            if (success) {
                System.out.println("Status: SUCCESS");
            } else {
                System.out.println("Status: FAILED");
                System.out.println("Reason: " + failureReason);
            }

            if (success || totalDistance > 0 || totalTimeSeconds > 0) {
                System.out.println("\n--- Breguet Validation ---");
                System.out.println("Passed: " + breguetPassed);
                System.out.println("Predicted Fuel Consumed: " + predictedFuelConsumed + " kg");

                System.out.println("\n--- Flight Summary ---");
                System.out.println("Total Time: " + totalTimeSeconds + " seconds (" + (totalTimeSeconds / 60) + " minutes)");
                System.out.println("Total Distance: " + totalDistance + " meters");
                System.out.println("Fuel Consumed: " + fuelConsumed + " kg");
                System.out.println("Fuel Remaining: " + fuelRemaining + " kg");
            }

            if (success && breguetPassed) {
                System.out.println("\nThe Flight Plan passed all validations and simulation. State has been updated to APPROVED.");
            } else {
                System.out.println("\nThe Flight Plan failed validation/simulation. State has been updated to REJECTED.");
            }

        } catch (Exception e) {
            System.out.println("\nError testing flight plan remotely: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Test/Validate Flight Plan";
    }
}
