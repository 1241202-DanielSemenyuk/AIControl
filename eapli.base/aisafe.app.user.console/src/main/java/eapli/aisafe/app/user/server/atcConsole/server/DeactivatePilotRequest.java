package eapli.aisafe.app.user.server.atcConsole.server;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.pilotmanagement.application.RemovePilotController;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.aisafe.pilotmanagement.repositories.PilotRepository;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Optional;

public class DeactivatePilotRequest implements ProtocolRequest {

    private final String originalRequest;
    private final String[] arguments;
    private RemovePilotController controller;

    public DeactivatePilotRequest(final String originalRequest, final String[] arguments) {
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

        if (arguments.length < 1) {
            return ProtocolRequest.ProtocolRequestUtils.buildBadRequest(originalRequest, "Usage: DEACTIVATE_PILOT,<email>");
        }

        try {
            final String emailStr = arguments[0].trim();
            final PilotRepository pilotRepo = PersistenceContext.repositories().pilots();
            final Optional<Pilot> pilotOpt = pilotRepo.findByEmail(EmailAddress.valueOf(emailStr));

            if (!pilotOpt.isPresent()) {
                return ProtocolRequest.ProtocolRequestUtils.buildServerError(originalRequest, "Pilot not found: " + emailStr);
            }

            getController().deactivatePilot(pilotOpt.get());
            return "SUCCESS: Pilot " + emailStr + " deactivated.";
        } catch (final Exception e) {
            return ProtocolRequest.ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
