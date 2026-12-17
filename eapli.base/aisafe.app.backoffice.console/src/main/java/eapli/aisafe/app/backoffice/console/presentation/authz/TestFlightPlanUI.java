package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.aisafe.flight.application.TestFlightPlanController;
import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.dto.FlightPlanSummaryDTO;
import eapli.aisafe.flight.dto.FlightSimulationResultDTO;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;

public class TestFlightPlanUI extends AbstractUI {

    private final TestFlightPlanController theController = new TestFlightPlanController(
            AuthzRegistry.authorizationService(), PersistenceContext.repositories());

    @Override
    protected boolean doShow() {
        System.out.println("--- Test/Validate Flight Plan ---");

        Iterable<Flight> pendingFlights = theController.getPendingFlights();
        SelectWidget<Flight> flightSelector = new SelectWidget<>("Select a Flight with pending flight plans:", pendingFlights);
        flightSelector.show();
        Flight selectedFlight = flightSelector.selectedElement();

        if (selectedFlight == null) {
            System.out.println("No flight selected. Exiting.");
            return false;
        }

        Iterable<FlightPlanSummaryDTO> draftPlans = theController.getDraftFlightPlans(selectedFlight.identity().toString());
        SelectWidget<FlightPlanSummaryDTO> planSelector = new SelectWidget<>("Select a Flight Plan to test:", draftPlans);
        planSelector.show();
        FlightPlanSummaryDTO selectedPlan = planSelector.selectedElement();

        if (selectedPlan == null) {
            System.out.println("No flight plan selected. Exiting.");
            return false;
        }

        System.out.println("\nRunning validation and simulation...");

        try {
            FlightSimulationResultDTO result = theController.testFlightPlan(selectedFlight.identity().toString(), selectedPlan.id);

            System.out.println("\n--- Simulation Result ---");
            if (result.success) {
                System.out.println("Status: SUCCESS");
            } else {
                System.out.println("Status: FAILED");
                System.out.println("Reason: " + result.failureReason);
            }

            if (result.success || result.totalDistance > 0 || result.totalTimeSeconds > 0) {
                System.out.println("\n--- Breguet Validation ---");
                System.out.println("Passed: " + result.breguetPassed);
                System.out.println("Predicted Fuel Consumed: " + result.predictedFuelConsumed + " kg");

                System.out.println("\n--- Flight Summary ---");
                System.out.println("Total Time: " + result.totalTimeSeconds + " seconds (" + (result.totalTimeSeconds / 60) + " minutes)");
                System.out.println("Total Distance: " + result.totalDistance + " meters");
                System.out.println("Fuel Consumed: " + result.fuelConsumed + " kg");
                System.out.println("Fuel Remaining: " + result.fuelRemaining + " kg");
            }

            if (result.success && result.breguetPassed) {
                System.out.println("\nThe Flight Plan passed all validations and simulation. State has been updated to APPROVED.");
            } else {
                System.out.println("\nThe Flight Plan failed validation/simulation. State has been updated to REJECTED.");
            }

        } catch (Exception e) {
            System.out.println("\nError testing flight plan: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Test/Validate Flight Plan";
    }
}
