package eapli.aisafe.app.user.server.server;



/**
 * Base class for error responses (malformed requests, unknown commands, server errors).
 */
public abstract class CommonErrorRequest implements ProtocolRequest {
    protected final String originalRequest;
    protected final String errorDescription;

    public CommonErrorRequest(String originalRequest, String errorDescription) {
        this.originalRequest = originalRequest;
        this.errorDescription = errorDescription;
    }

    @Override
    public String execute() {
        return buildResponse();
    }

    protected abstract String messageType();

    protected String buildResponse() {
        return messageType() + ": " + errorDescription + "\n";
    }
}