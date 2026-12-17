package eapli.aisafe.app.user.server.atcConsole.server;

import eapli.aisafe.aircraft.DTO.AircraftDTO;
import eapli.aisafe.aircraft.application.DecommissionAircraftController;
import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Optional;
import java.util.stream.StreamSupport;

public class DecommissionAircraftRequest implements ProtocolRequest {

    private final String originalRequest;
    private final String registration;
    private DecommissionAircraftController controller;

    public DecommissionAircraftRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest;
        this.registration = (arguments != null && arguments.length > 0) ? arguments[0].trim() : null;
    }

    private DecommissionAircraftController getController() {
        if (controller == null) {
            controller = new DecommissionAircraftController(
                    AuthzRegistry.authorizationService(), PersistenceContext.repositories());
        }
        return controller;
    }

    /**
     * For testing purposes.
     */
    public void setController(final DecommissionAircraftController controller) {
        this.controller = controller;
    }

    @Override
    public String execute() {
        if (registration == null) {
            return ProtocolRequest.ProtocolRequestUtils.buildBadRequest(originalRequest, "Usage: DECOMMISSION_AIRCRAFT,<registration>");
        }

        try {
            final Iterable<AircraftDTO> aircrafts = getController().getAircraftsPerCompany();
            final Optional<AircraftDTO> target = StreamSupport.stream(aircrafts.spliterator(), false)
                    .filter(dto -> dto.aircraftRegistration.toString().equalsIgnoreCase(registration))
                    .findFirst();

            if (target.isEmpty()) {
                return "ERROR: Aircraft " + registration + " not found in your company fleet.";
            }

            if (getController().decommissionAircraft(target.get())) {
                return "SUCCESS: Aircraft " + registration + " decommissioned.";
            } else {
                return "ERROR: Could not decommission aircraft " + registration + ". Check for pending flights.";
            }
        } catch (final Exception e) {
            return ProtocolRequest.ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
