package eapli.aisafe.app.user.server.pilotClientApp;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.app.user.server.server.ProtocolResponseBuilder;
import eapli.aisafe.flight.application.CreateFlightPlanController;
import eapli.aisafe.flight.domain.FlightPlanContent;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Arrays;

public class GetFlightPlanTypesRequest implements ProtocolRequest {
    private final String originalRequest;

    public GetFlightPlanTypesRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest == null ? "" : originalRequest;
    }

    @Override
    public String execute() {
        try {
            CreateFlightPlanController ctrl = new CreateFlightPlanController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());
            Iterable<FlightPlanContent.Type> types = ctrl.getFlightPlanTypes();
            java.util.List<String> typesList = new java.util.ArrayList<>();
            for (FlightPlanContent.Type t : types) {
                typesList.add(t.name());
            }
            return new ProtocolResponseBuilder().success().withData(String.join(",", typesList)).build();
        } catch (Exception e) {
            return ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
