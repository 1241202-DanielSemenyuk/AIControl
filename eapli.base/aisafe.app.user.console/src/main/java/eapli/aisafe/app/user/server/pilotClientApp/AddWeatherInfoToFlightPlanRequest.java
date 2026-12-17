package eapli.aisafe.app.user.server.pilotClientApp;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.app.user.server.server.ProtocolResponseBuilder;
import eapli.aisafe.flight.application.InsertWeatherDataController;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.HashSet;
import java.util.Set;

public class AddWeatherInfoToFlightPlanRequest implements ProtocolRequest {

    private final String rawInput;
    private final String[] arguments;

    public AddWeatherInfoToFlightPlanRequest(final String rawInput, final String[] arguments) {
        this.rawInput = rawInput;
        this.arguments = arguments;
    }

    @Override
    public String execute() {
        // ADD_WEATHER_INFO,flightDesignator,flightPlanId,weatherId1,weatherId2,...
        if (arguments.length < 3) {
            return ProtocolRequestUtils.buildBadRequest(rawInput,
                    "Usage: ADD_WEATHER_INFO,flightDesignator,flightPlanId,weatherId1,...");
        }

        try {
            String flightDesignator = arguments[0];
            Long flightPlanId = Long.parseLong(arguments[1]);
            Set<Long> weatherDataIds = new HashSet<>();
            for (int i = 2; i < arguments.length; i++) {
                weatherDataIds.add(Long.parseLong(arguments[i]));
            }

            InsertWeatherDataController controller = new InsertWeatherDataController(
                    AuthzRegistry.authorizationService(), PersistenceContext.repositories());

            controller.addWeatherInformationToFlightPlan(flightDesignator, flightPlanId, weatherDataIds);

            ProtocolResponseBuilder builder = new ProtocolResponseBuilder();
            builder.addRow("OK");
            return builder.build();

        } catch (NumberFormatException e) {
            return ProtocolRequestUtils.buildBadRequest(rawInput, "Invalid number format for IDs");
        } catch (Exception e) {
            return ProtocolRequestUtils.buildServerError(rawInput, e.getMessage());
        }
    }
}
