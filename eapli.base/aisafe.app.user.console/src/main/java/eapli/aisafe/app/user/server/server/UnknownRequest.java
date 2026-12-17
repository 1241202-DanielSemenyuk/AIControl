package eapli.aisafe.app.user.server.server;

public class UnknownRequest extends BaseErrorRequest {
    public UnknownRequest(final String request) {
        super(request, "Unknown command");
    }

    @Override
    protected String messageType() {
        return "UNKNOWN_REQUEST";
    }
}
