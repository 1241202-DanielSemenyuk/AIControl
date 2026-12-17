package eapli.aisafe.app.user.server.pilotClientApp;

import eapli.aisafe.Application;
import eapli.aisafe.app.user.server.server.*;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.aisafe.app.user.server.weatherperson.ListAirControlAreasRequest;
import eapli.aisafe.app.user.server.weatherperson.ListWeatherDataRequest;
import eapli.aisafe.app.user.server.atcConsole.server.ATCBadRequest;

import java.util.Arrays;

public class PilotMessageParser implements MessageParser {

    private final static String SERVICE = "PILOT_CLIENT_APP";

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
            System.out.println("[DEBUG_SERVER] Pilot Command parsed: '" + command + "'");
            String[] arguments = tokens.length > 1 ? Arrays.copyOfRange(tokens, 1, tokens.length) : new String[0];

            String serverIp = Application.settings().getRemoteLoggingServerSendIp();
            int serverPort = Application.settings().getRemoteLoggingServerSendPort();

            switch (command) {
                case "PILOT_AUTH":
                    return new CommonAuthRequest(rawInput, arguments, context,
                            AiSafeRoles.PILOT, SERVICE);
                case "LOGOUT":
                    return new CommonLogoutRequest(rawInput, context, SERVICE, serverIp, serverPort);
                case "CHECK_FLIGHT":
                    return new CheckFlightRequest(rawInput, arguments);
                case "CREATE_FLIGHT":
                    return new CreateFlightRequest(rawInput, arguments);
                case "GET_ROUTE_SCHEDULES":
                    return new GetRouteSchedulesRequest(rawInput, arguments);
                case "GET_FLIGHT_PLAN_TYPES":
                    return new GetFlightPlanTypesRequest(rawInput, arguments);
                case "CREATE_FLIGHT_PLAN":
                    return new CreateFlightPlanRequest(rawInput, arguments);
                case "CREATE_FLIGHT_PLAN_FROM_FILE":
                    return new CreateFlightPlanFromFileRequest(rawInput, arguments);
                case "GET_PENDING_FLIGHTS":
                    return new GetPendingFlightsRequest(rawInput, arguments);
                case "GET_DRAFT_FLIGHT_PLANS":
                    return new GetDraftFlightPlansRequest(rawInput, arguments);
                case "TEST_FLIGHT_PLAN":
                    return new TestFlightPlanRequest(rawInput, arguments);
                case "LIST_AIR_CONTROL_AREAS":
                    return new ListAirControlAreasRequest(rawInput, arguments);
                case "LIST_WEATHER_DATA":
                    return new ListWeatherDataRequest(rawInput, arguments);
                case "GET_WEATHER_FOR_ACA_AND_FP":
                    return new GetWeatherDataForAcaAndFlightPlanRequest(rawInput, arguments);
                case "ADD_WEATHER_INFO":
                    return new AddWeatherInfoToFlightPlanRequest(rawInput, arguments);
                default:
                    return new ATCBadRequest(rawInput, "Unknown command: " + command);
            }
        } catch (Exception e) {
            return new ATCBadRequest(rawInput, "Parse error: " + e.getMessage());
        }
    }
}
