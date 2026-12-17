package eapli.aisafe.app.user.server.pilotClientApp;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.app.user.server.server.ProtocolResponseBuilder;
import eapli.aisafe.flight.application.CreateFlightPlanController;
import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Arrays;
import java.util.Optional;

public class CheckFlightRequest implements ProtocolRequest {
    private final String originalRequest;
    private final String[] arguments;

    public CheckFlightRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest == null ? "" : originalRequest;
        this.arguments = arguments == null ? new String[0] : Arrays.copyOf(arguments, arguments.length);
    }

    @Override
    public String execute() {
        if (arguments.length < 1) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest, "Expected: CHECK_FLIGHT,<designator>");
        }
        try {
            CreateFlightPlanController ctrl = new CreateFlightPlanController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());
            Optional<Flight> flight = ctrl.getFlight(arguments[0].trim());
            if (flight.isPresent()) {
                return new ProtocolResponseBuilder().success().withData("EXISTS").build();
            }
            return new ProtocolResponseBuilder().success().withData("NOT_FOUND").build();
        } catch (Exception e) {
            return ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
