package eapli.aisafe.app.user.server.atcConsole.server;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.flightRoute.DTO.FlightRouteDTO;
import eapli.aisafe.flightRoute.application.CreateFlightRouteController;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

public class CreateFlightRouteRequest implements ProtocolRequest {

    private final String originalRequest;
    private final String[] arguments;
    private CreateFlightRouteController controller;

    public CreateFlightRouteRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest;
        this.arguments = arguments;
    }

    private CreateFlightRouteController getController() {
        if (controller == null) {
            controller = new CreateFlightRouteController(
                    AuthzRegistry.authorizationService(), PersistenceContext.repositories());
        }
        return controller;
    }

    /**
     * For testing purposes.
     */
    public void setController(final CreateFlightRouteController controller) {
        this.controller = controller;
    }

    @Override
    public String execute() {
        if (arguments.length < 6) {
            return ProtocolRequest.ProtocolRequestUtils.buildBadRequest(originalRequest,
                    "Usage: CREATE_FLIGHT_ROUTE,<startAirportId>,<endAirportId>,<loadType>,<routeType>,<activationDate(YYYY-MM-DD)>,<deactivationDate(YYYY-MM-DD)>[,<scheduledDates...>]");
        }

        try {
            final Long startAirportId = Long.parseLong(arguments[0].trim());
            final Long endAirportId = Long.parseLong(arguments[1].trim());
            final String loadType = arguments[2].trim();
            final String routeType = arguments[3].trim();
            final Calendar activationDate = parseDate(arguments[4].trim());
            final Calendar deactivationDate = parseDate(arguments[5].trim());

            List<String> scheduledDates = List.of();
            if (arguments.length > 6) {
                scheduledDates = Arrays.asList(Arrays.copyOfRange(arguments, 6, arguments.length));
            }

            final FlightRouteDTO dto = new FlightRouteDTO(startAirportId, endAirportId, loadType, routeType,
                    activationDate, deactivationDate, scheduledDates);

            if (getController().createFlightRoute(dto)) {
                return "SUCCESS: Flight route created.";
            } else {
                return "ERROR: Could not create flight route. Possible duplicate.";
            }
        } catch (final Exception e) {
            return ProtocolRequest.ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }

    private Calendar parseDate(String dateStr) {
        try {
            String[] parts = dateStr.split("-");
            Calendar cal = Calendar.getInstance();
            if (parts.length == 3) {
                // Try YYYY-MM-DD
                if (parts[0].length() == 4) {
                    cal.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
                } else {
                    // Try DD-MM-YYYY as fallback
                    cal.set(Integer.parseInt(parts[2]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[0]));
                }
            }
            return cal;
        } catch (Exception e) {
            return Calendar.getInstance();
        }
    }
}
