package eapli.aisafe.app.user.server.pilotClientApp;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.app.user.server.server.ProtocolResponseBuilder;
import eapli.aisafe.flight.application.CreateFlightPlanController;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Arrays;

public class CreateFlightRequest implements ProtocolRequest {
    private final String originalRequest;
    private final String[] arguments;

    public CreateFlightRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest == null ? "" : originalRequest;
        this.arguments = arguments == null ? new String[0] : Arrays.copyOf(arguments, arguments.length);
    }

    @Override
    public String execute() {
        if (arguments.length < 3) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest, "Expected: CREATE_FLIGHT,<designator>,<routeCode>,<aircraftReg>");
        }
        try {
            CreateFlightPlanController ctrl = new CreateFlightPlanController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());
            ctrl.createFlight(arguments[0].trim(), arguments[1].trim(), arguments[2].trim());
            return new ProtocolResponseBuilder().success().withData("FLIGHT_CREATED").build();
        } catch (Exception e) {
            return ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
