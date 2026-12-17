package eapli.aisafe.app.user.server.pilotClientApp;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.app.user.server.server.ProtocolResponseBuilder;
import eapli.aisafe.flight.application.TestFlightPlanController;
import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

public class GetPendingFlightsRequest implements ProtocolRequest {
    private final String originalRequest;

    public GetPendingFlightsRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest == null ? "" : originalRequest;
    }

    @Override
    public String execute() {
        try {
            TestFlightPlanController ctrl = new TestFlightPlanController(AuthzRegistry.authorizationService(),
                    PersistenceContext.repositories());
            Iterable<Flight> flights = ctrl.getPendingFlights();
            ProtocolResponseBuilder builder = new ProtocolResponseBuilder().success();
            for (Flight f : flights) {
                builder.addRow(f.identity().toString());
            }
            return builder.build();
        } catch (Exception e) {
            return ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
