package eapli.aisafe.app.user.server.pilotClientApp;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.app.user.server.server.ProtocolResponseBuilder;
import eapli.aisafe.flight.application.CreateFlightPlanController;
import eapli.aisafe.flightRoute.domain.Schedule;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;

public class GetRouteSchedulesRequest implements ProtocolRequest {
    private final String originalRequest;
    private final String[] arguments;

    public GetRouteSchedulesRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest == null ? "" : originalRequest;
        this.arguments = arguments == null ? new String[0] : Arrays.copyOf(arguments, arguments.length);
    }

    @Override
    public String execute() {
        if (arguments.length < 1) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest, "Expected: GET_ROUTE_SCHEDULES,<designator>");
        }
        try {
            CreateFlightPlanController ctrl = new CreateFlightPlanController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());
            Iterable<Schedule> schedules = ctrl.getRouteSchedules(arguments[0].trim());
            ProtocolResponseBuilder builder = new ProtocolResponseBuilder().success();
            for (Schedule s : schedules) {
                if (s.isCharter()) {
                    builder.addRow(s.specificDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " at " + s.time());
                } else {
                    builder.addRow("Every " + s.weekDay() + " at " + s.time());
                }
            }
            return builder.build();
        } catch (Exception e) {
            return ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
