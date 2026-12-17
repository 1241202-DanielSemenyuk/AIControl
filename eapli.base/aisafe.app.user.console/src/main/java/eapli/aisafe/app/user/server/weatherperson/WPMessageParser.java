package eapli.aisafe.app.user.server.weatherperson;

import eapli.aisafe.Application;
import eapli.aisafe.app.user.server.server.*;

import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import java.util.Arrays;
import java.util.Locale;

public class WPMessageParser implements MessageParser {

    private final static String SERVICE = "WEATHER_PERSON_CLIENT_APP";

    @Override
    public String getServiceType() {
        return SERVICE;
    }

    @Override
    public ProtocolRequest parse(final String rawInput, ClientContext context) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            return new WPBadRequest(rawInput, "Empty input");
        }

        try {
            final String[] tokens = rawInput.trim().split(",", -1);
            for (int i = 0; i < tokens.length; i++) {
                tokens[i] = tokens[i].trim();
            }

            final String command = tokens[0].toUpperCase(Locale.ROOT);
            final String[] arguments = tokens.length > 1
                    ? Arrays.copyOfRange(tokens, 1, tokens.length)
                    : new String[0];

            String serverIp = Application.settings().getRemoteLoggingServerSendIp();
            int serverPort = Application.settings().getRemoteLoggingServerSendPort();

            switch (command) {
                case "WEATHER_PERSON_AUTH":
                    return new CommonAuthRequest(rawInput, arguments, context, AiSafeRoles.WEATHER_PERSON, SERVICE);
                case "LOGOUT":
                    return new CommonLogoutRequest(rawInput, context, SERVICE, serverIp, serverPort);
                case "REGISTER_WEATHER_DATA":
                    return new RegisterWeatherDataRequest(rawInput, arguments);
                case "LIST_WEATHER_DATA":
                case "CONSULT_WEATHER_DATA":
                    return new ListWeatherDataRequest(rawInput, arguments);
                case "LIST_AIR_CONTROL_AREAS":
                    return new ListAirControlAreasRequest(rawInput, arguments);
                case "IMPORT_BULK_WEATHER_DATA":
                    return new ImportBulkWeatherDataRequest(rawInput, arguments);
                default:
                    return new WPBadRequest(rawInput, "Unknown command: " + command);
            }
        } catch (final RuntimeException e) {
            return new WPBadRequest(rawInput, "Parse error: " + e.getMessage());
        }
    }
}
