package eapli.aisafe.app.user.server.pilotClientApp;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.app.user.server.server.ProtocolResponseBuilder;
import eapli.aisafe.flight.application.CreateFlightPlanController;
import eapli.aisafe.flight.domain.FlightPlanContent;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Base64;

public class CreateFlightPlanRequest implements ProtocolRequest {
    private final String originalRequest;
    private final String[] arguments;

    public CreateFlightPlanRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest == null ? "" : originalRequest;
        this.arguments = arguments == null ? new String[0] : Arrays.copyOf(arguments, arguments.length);
    }

    @Override
    public String execute() {
        if (arguments.length < 4) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest, "Expected: CREATE_FLIGHT_PLAN,<designator>,<datetime>,<type>,<base64dsl>");
        }
        try {
            CreateFlightPlanController ctrl = new CreateFlightPlanController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());
            
            String designator = arguments[0].trim();
            LocalDateTime dateTime = LocalDateTime.parse(arguments[1].trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
            FlightPlanContent.Type type = FlightPlanContent.Type.valueOf(arguments[2].trim());
            String base64Dsl = arguments[3].trim();
            
            String dslContent = new String(Base64.getDecoder().decode(base64Dsl));

            ctrl.createFlightPlan(designator, dateTime, dslContent, type);
            return new ProtocolResponseBuilder().success().withData("FLIGHT_PLAN_CREATED").build();
        } catch (Exception e) {
            return ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
