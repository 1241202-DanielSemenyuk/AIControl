package eapli.aisafe.app.user.server.server;


/**
 * Represents a parsed protocol request from a TCP client.
 * Each implementation handles a specific command/use case.
 */
public interface ProtocolRequest {
    /**
     * Execute the request and return the response string to send to client.
     */
    String execute();

    /**
     * Indicates whether this request should close the connection.
     */
    default boolean isGoodbye() {
        return false;
    }


    public class ProtocolRequestUtils {
        public static String buildServerError(String originalRequest, String errorDescription) {
            return new ProtocolResponseBuilder().serverError(originalRequest, errorDescription).build();
        }

        public static String buildBadRequest(String originalRequest, String errorDescription) {
            return new ProtocolResponseBuilder().badRequest(originalRequest, errorDescription).build();
        }
    }
}
