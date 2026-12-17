package eapli.aisafe.app.user.server.server;

import eapli.aisafe.app.user.server.atcConsole.server.ATCMessageParser;
import eapli.aisafe.app.user.server.pilotClientApp.PilotMessageParser;
import eapli.aisafe.app.user.server.weatherperson.WPMessageParser;

import java.util.Locale;

/**
 * Factory that instantiates the correct MessageParser based on the authentication code
 * in the first message.
 */
public class UserAppMessageParserFactory implements MessageParserFactory {

    @Override
    public MessageParser getParser(String initialMessage) {
        if (initialMessage == null || initialMessage.trim().isEmpty()) {
            return new FallbackMessageParser();
        }

        final String command = initialMessage.trim()
                .split(",", 2)[0]
                .trim()
                .toUpperCase(Locale.ROOT);

        if ("WEATHER_PERSON_AUTH".equals(command)) {
            return new WPMessageParser();
        } else if ("ATC_AUTH".equals(command)) {
            return new ATCMessageParser();
        } else if ("PILOT_AUTH".equals(command)) {
            return new PilotMessageParser();
        }

        return new FallbackMessageParser();
    }

    /**
     * Fallback parser for unknown or invalid initial commands.
     */
    private static class FallbackMessageParser implements MessageParser {
        @Override
        public ProtocolRequest parse(String rawInput, ClientContext context) {
            return new UnknownRequest(rawInput);
        }
    }
}
