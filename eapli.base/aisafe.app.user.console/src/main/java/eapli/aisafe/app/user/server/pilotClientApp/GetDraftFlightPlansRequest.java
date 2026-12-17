package eapli.aisafe.app.user.server.pilotClientApp;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.app.user.server.server.ProtocolResponseBuilder;
import eapli.aisafe.flight.application.TestFlightPlanController;
import eapli.aisafe.flight.dto.FlightPlanSummaryDTO;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Arrays;

public class GetDraftFlightPlansRequest implements ProtocolRequest {
    private final String originalRequest;
    private final String[] arguments;

    public GetDraftFlightPlansRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest == null ? "" : originalRequest;
        this.arguments = arguments == null ? new String[0] : Arrays.copyOf(arguments, arguments.length);
    }

    @Override
    public String execute() {
        if (arguments.length < 1) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest, "Expected: GET_DRAFT_FLIGHT_PLANS,<flightId>");
        }
        try {
            TestFlightPlanController ctrl = new TestFlightPlanController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());
            Iterable<FlightPlanSummaryDTO> plans = ctrl.getDraftFlightPlans(arguments[0].trim());
            ProtocolResponseBuilder builder = new ProtocolResponseBuilder().success();
            for (FlightPlanSummaryDTO p : plans) {
                builder.addRow(p.id, p.state, p.departureTime);
            }
            return builder.build();
        } catch (Exception e) {
            return ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
