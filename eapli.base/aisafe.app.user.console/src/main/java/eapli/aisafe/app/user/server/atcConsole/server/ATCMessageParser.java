package eapli.aisafe.app.user.server.atcConsole.server;

import eapli.aisafe.Application;
import eapli.aisafe.app.user.server.server.*;

import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import java.util.Arrays;

public class ATCMessageParser implements MessageParser {

    private final static String SERVICE = "ATC_CLIENT_APP";

    @Override
    public String getServiceType() {
        return SERVICE;
    }

    @Override
    public ProtocolRequest parse(String rawInput, ClientContext context) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            return new ATCBadRequest(rawInput, "Empty input");
        }
        try {
            String[] tokens = rawInput.trim().split(",");
            for (int i = 0; i < tokens.length; i++) {
                tokens[i] = tokens[i].trim();
            }
            String command = tokens[0].toUpperCase();
            System.out.println("[DEBUG_SERVER] Command parsed: '" + command + "' from input: '" + rawInput + "'");
            String[] arguments = tokens.length > 1 ? Arrays.copyOfRange(tokens, 1, tokens.length) : new String[0];

            String serverIp = Application.settings().getRemoteLoggingServerSendIp();
            int serverPort = Application.settings().getRemoteLoggingServerSendPort();

            switch (command) {
                case "ATC_AUTH":
                    return new CommonAuthRequest(rawInput, arguments, context,
                            AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR, SERVICE);
                case "LOGOUT":
                    return new CommonLogoutRequest(rawInput, context, SERVICE, serverIp, serverPort);
                case "ADD_AIRCRAFT":
                    return new AddAircraftRequest(rawInput, arguments);
                case "DECOMMISSION_AIRCRAFT":
                    return new DecommissionAircraftRequest(rawInput, arguments);
                case "LIST_FLEET":
                    return new ListAircraftFleetRequest(rawInput, arguments);
                case "LIST_AIRCRAFT_MODELS":
                    return new ListAircraftModelsRequest(rawInput, arguments);
                case "LIST_MANUFACTURERS":
                    return new ListManufacturersRequest(rawInput, arguments);
                case "LIST_AIRPORTS":
                    return new ListAirportsRequest(rawInput, arguments);
                case "LIST_COUNTRIES":
                    return new ListCountriesRequest(rawInput, arguments);
                case "LIST_ENGINE_MODELS":
                    return new ListEngineModelsRequest(rawInput, arguments);
                case "CREATE_FLIGHT_ROUTE":
                    return new CreateFlightRouteRequest(rawInput, arguments);
                case "ADD_PILOT":
                    return new AddPilotRequest(rawInput, arguments);
                case "LIST_PILOTS":
                    return new ListPilotsRequest(rawInput, arguments);
                case "GET_ACTIVE_PILOTS":
                    return new GetActivePilotsRequest(rawInput, arguments);
                case "DEACTIVATE_PILOT":
                    return new DeactivatePilotRequest(rawInput, arguments);
                default:
                    return new ATCBadRequest(rawInput, "Unknown command: " + command);
            }
        } catch (Exception e) {
            return new ATCBadRequest(rawInput, "Parse error: " + e.getMessage());
        }
    }
}
