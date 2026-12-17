package eapli.aisafe.app.user.server.pilotClientApp;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.app.user.server.server.ProtocolResponseBuilder;
import eapli.aisafe.flight.application.CreateFlightPlanFromFileController;
import eapli.aisafe.flight.domain.FlightPlanContent;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Arrays;
import java.util.Base64;

public class CreateFlightPlanFromFileRequest implements ProtocolRequest {
    private final String originalRequest;
    private final String[] arguments;

    public CreateFlightPlanFromFileRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest == null ? "" : originalRequest;
        this.arguments = arguments == null ? new String[0] : Arrays.copyOf(arguments, arguments.length);
    }

    @Override
    public String execute() {
        if (arguments.length < 3) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest, "Expected: CREATE_FLIGHT_PLAN_FROM_FILE,<aircraftReg>,<type>,<base64dsl>");
        }
        try {
            CreateFlightPlanFromFileController ctrl = new CreateFlightPlanFromFileController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());
            
            String aircraftReg = arguments[0].trim();
            FlightPlanContent.Type type = FlightPlanContent.Type.valueOf(arguments[1].trim());
            String base64Dsl = arguments[2].trim();
            
            String dslContent = new String(Base64.getDecoder().decode(base64Dsl));

            ctrl.createFlightPlanFromFile(aircraftReg, dslContent, type);
            return new ProtocolResponseBuilder().success().withData("FLIGHT_PLAN_FROM_FILE_CREATED").build();
        } catch (Exception e) {
            return ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
