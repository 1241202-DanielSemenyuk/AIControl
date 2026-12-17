package eapli.aisafe.app.user.server.server;

/**
 * Parses raw input string from TCP client into a ProtocolRequest.
 * Implementations are domain-specific (e.g., CSV parser, JSON parser).
 */
public interface MessageParser {
    /**
     * Parses the given raw input and returns the corresponding protocol request.
     * 
     * @param rawInput The raw input string
     * @param context  The client context containing IP and Port
     * @return The ProtocolRequest to execute
     */
    ProtocolRequest parse(String rawInput, ClientContext context);

    /**
     * Returns the service type associated with this parser.
     * 
     * @return The service type as a String
     */
    default String getServiceType() {
        return "UNKNOWN";
    }
}
