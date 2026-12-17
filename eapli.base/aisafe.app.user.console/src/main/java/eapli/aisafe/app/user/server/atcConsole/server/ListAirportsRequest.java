package eapli.aisafe.app.user.server.atcConsole.server;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.flightRoute.DTO.AirportDTO;
import eapli.aisafe.flightRoute.application.CreateFlightRouteController;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.List;

public class ListAirportsRequest implements ProtocolRequest {

    private final String originalRequest;
    private CreateFlightRouteController controller;

    public ListAirportsRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest;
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
        try {
            final List<AirportDTO> airports = getController().allAirports();
            final StringBuilder sb = new StringBuilder();
            sb.append("AIRPORT_LIST_START\n");
            for (final AirportDTO dto : airports) {
                sb.append(String.format("%d,%s\n",
                        dto.id,
                        dto.IATACode));
            }
            sb.append("AIRPORT_LIST_END");
            return sb.toString();
        } catch (final Exception e) {
            return ProtocolRequest.ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
