package eapli.aisafe.app.user.server.atcConsole.server;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.pilotmanagement.application.ListPilotsController;
import eapli.aisafe.pilotmanagement.application.dto.PilotDTO;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

public class ListPilotsRequest implements ProtocolRequest {

    private final String originalRequest;
    private final String[] arguments;
    private ListPilotsController controller;

    public ListPilotsRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest;
        this.arguments = arguments;
    }

    private ListPilotsController getController() {
        if (controller == null) {
            controller = new ListPilotsController();
        }
        return controller;
    }

    public void setController(final ListPilotsController controller) {
        this.controller = controller;
    }

    @Override
    public String execute() {
        if (!AuthzRegistry.authorizationService().session().isPresent()) {
            return ProtocolRequest.ProtocolRequestUtils.buildServerError(originalRequest, "Session not found or expired.");
        }

        if (arguments.length < 2) {
            return ProtocolRequest.ProtocolRequestUtils.buildBadRequest(originalRequest, "Usage: LIST_PILOTS,<page>,<pageSize>");
        }

        try {
            int page = Integer.parseInt(arguments[0].trim());
            int pageSize = Integer.parseInt(arguments[1].trim());

            final Iterable<PilotDTO> pilots = getController().allPilots(page, pageSize);
            final StringBuilder sb = new StringBuilder();
            sb.append("PILOTS_LIST_START\n");
            for (final PilotDTO dto : pilots) {
                sb.append(String.format("%s,%s,%s\n",
                        dto.email(),
                        dto.companyId(),
                        dto.certifiedAircraftModelIds().toString()));
            }
            sb.append("PILOTS_LIST_END");
            return sb.toString();
        } catch (final Exception e) {
            return ProtocolRequest.ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
