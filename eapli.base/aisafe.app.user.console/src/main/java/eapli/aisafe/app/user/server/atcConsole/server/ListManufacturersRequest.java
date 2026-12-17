package eapli.aisafe.app.user.server.atcConsole.server;

import eapli.aisafe.aircraft.application.ListFleetController;
import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.registeraircraftmodel.DTO.ManufacturerDTO;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

public class ListManufacturersRequest implements ProtocolRequest {

    private final String originalRequest;
    private ListFleetController controller;

    public ListManufacturersRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest;
    }

    private ListFleetController getController() {
        if (controller == null) {
            controller = new ListFleetController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());
        }
        return controller;
    }

    /**
     * For testing purposes.
     */
    public void setController(final ListFleetController controller) {
        this.controller = controller;
    }

    @Override
    public String execute() {
        try {
            final Iterable<ManufacturerDTO> manufacturers = getController().getManufacturers();
            final StringBuilder sb = new StringBuilder();
            sb.append("MANUFACTURER_LIST_START\n");
            for (final ManufacturerDTO dto : manufacturers) {
                sb.append(String.format("%d,%s,%s\n",
                        dto.id,
                        dto.name,
                        dto.countryID));
            }
            sb.append("MANUFACTURER_LIST_END");
            return sb.toString();
        } catch (final Exception e) {
            return ProtocolRequest.ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
