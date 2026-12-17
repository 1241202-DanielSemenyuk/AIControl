package eapli.aisafe.app.user.server.pilotClientApp;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.app.user.server.server.ProtocolResponseBuilder;
import eapli.aisafe.flight.application.TestFlightPlanController;
import eapli.aisafe.flight.dto.FlightSimulationResultDTO;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Arrays;

public class TestFlightPlanRequest implements ProtocolRequest {
    private final String originalRequest;
    private final String[] arguments;

    public TestFlightPlanRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest == null ? "" : originalRequest;
        this.arguments = arguments == null ? new String[0] : Arrays.copyOf(arguments, arguments.length);
    }

    @Override
    public String execute() {
        if (arguments.length < 2) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest, "Expected: TEST_FLIGHT_PLAN,<flightId>,<planId>");
        }
        try {
            TestFlightPlanController ctrl = new TestFlightPlanController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());
            FlightSimulationResultDTO res = ctrl.testFlightPlan(arguments[0].trim(), Long.parseLong(arguments[1].trim()));
            
            // Serialize DTO fields into CSV: success, failureReason, breguetPassed, fuelConsumed, fuelRemaining, predictedFuelConsumed, totalDistance, totalTimeSeconds
            String serialized = String.format("%b|%s|%b|%f|%f|%f|%f|%d",
                    res.success,
                    res.failureReason == null ? "" : res.failureReason.replace("|", "_"),
                    res.breguetPassed,
                    res.fuelConsumed,
                    res.fuelRemaining,
                    res.predictedFuelConsumed,
                    res.totalDistance,
                    res.totalTimeSeconds);
            return new ProtocolResponseBuilder().success().withData(serialized).build();
        } catch (Exception e) {
            return ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
