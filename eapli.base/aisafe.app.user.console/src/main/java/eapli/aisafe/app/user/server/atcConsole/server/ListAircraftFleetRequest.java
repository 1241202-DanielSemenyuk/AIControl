package eapli.aisafe.app.user.server.atcConsole.server;

import eapli.aisafe.aircraft.DTO.AircraftDTO;
import eapli.aisafe.aircraft.application.ListFleetController;
import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

public class ListAircraftFleetRequest implements ProtocolRequest {

    private final String originalRequest;
    private final String[] arguments;
    private ListFleetController controller;

    public ListAircraftFleetRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest;
        this.arguments = arguments;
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
            Iterable<AircraftDTO> aircrafts;
            if (arguments.length == 0) {
                aircrafts = getController().listFleet();
            } else {
                String type = arguments[0];
                switch (type) {
                    case "ALL":
                        aircrafts = getController().listFleet();
                        break;
                    case "MODEL":
                        if (arguments.length < 3) return ProtocolRequest.ProtocolRequestUtils.buildBadRequest(originalRequest, "Maker and Model names required");
                        aircrafts = getController().listFleetByModel(arguments[1], arguments[2]);
                        break;
                    case "MAKER":
                        if (arguments.length < 2) return ProtocolRequest.ProtocolRequestUtils.buildBadRequest(originalRequest, "Maker name required");
                        aircrafts = getController().listFleetByMaker(arguments[1]);
                        break;
                    case "CAPACITY":
                        if (arguments.length < 2) return ProtocolRequest.ProtocolRequestUtils.buildBadRequest(originalRequest, "Capacity required");
                        aircrafts = getController().listFleetByCapacity(Integer.parseInt(arguments[1]));
                        break;
                    case "AGE":
                        if (arguments.length < 2) return ProtocolRequest.ProtocolRequestUtils.buildBadRequest(originalRequest, "Age required");
                        aircrafts = getController().listFleetByAge(Integer.parseInt(arguments[1]));
                        break;
                    default:
                        aircrafts = getController().listFleet();
                }
            }

            final StringBuilder sb = getStringBuilder(aircrafts);
            return sb.toString();
        } catch (final Exception e) {
            return ProtocolRequest.ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }

    private static StringBuilder getStringBuilder(Iterable<AircraftDTO> aircrafts) {
        final StringBuilder sb = new StringBuilder();
        sb.append("FLEET_LIST_START\n");
        for (final AircraftDTO dto : aircrafts) {
            sb.append(String.format("%s,%d,%s,%s,%s,%d\n",
                    dto.aircraftRegistration,
                    dto.cabinConfiguration,
                    dto.operationalStatus,
                    dto.makerName,
                    dto.modelName,
                    dto.age));
        }
        sb.append("FLEET_LIST_END");
        return sb;
    }
}
