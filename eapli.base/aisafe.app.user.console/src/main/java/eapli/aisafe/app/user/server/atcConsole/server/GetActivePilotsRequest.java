package eapli.aisafe.app.user.server.atcConsole.server;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.pilotmanagement.application.RemovePilotController;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

public class GetActivePilotsRequest implements ProtocolRequest {

    private final String originalRequest;
    private final String[] arguments;
    private RemovePilotController controller;

    public GetActivePilotsRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest;
        this.arguments = arguments;
    }

    private RemovePilotController getController() {
        if (controller == null) {
            controller = new RemovePilotController();
        }
        return controller;
    }

    public void setController(final RemovePilotController controller) {
        this.controller = controller;
    }

    @Override
    public String execute() {
        if (!AuthzRegistry.authorizationService().session().isPresent()) {
            return ProtocolRequest.ProtocolRequestUtils.buildServerError(originalRequest, "Session not found or expired.");
        }

        try {
            final Iterable<Pilot> pilots = getController().activePilotsOfCompany();
            final StringBuilder sb = new StringBuilder();
            sb.append("ACTIVE_PILOTS_START\n");
            for (final Pilot pilot : pilots) {
                sb.append(String.format("%s,%d\n",
                        pilot.userProfileId().toString(),
                        pilot.companyId()));
            }
            sb.append("ACTIVE_PILOTS_END");
            return sb.toString();
        } catch (final Exception e) {
            return ProtocolRequest.ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
