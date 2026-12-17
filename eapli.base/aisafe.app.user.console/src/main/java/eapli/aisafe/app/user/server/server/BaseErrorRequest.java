package eapli.aisafe.app.user.server.server;

import eapli.framework.csv.CsvRecord;

public abstract class BaseErrorRequest implements ProtocolRequest {

    private final String request;
    private final String errorDescription;

    public BaseErrorRequest(final String request, final String errorDescription) {
        this.request = request;
        this.errorDescription = errorDescription;
    }

    @Override
    public String execute() {
        return buildResponse();
    }

    protected String buildResponse() {
        final Object[] fields = {
                messageType(),
                request,
                errorDescription
        };
        final boolean[] mask = { false, true, true };
        return CsvRecord.valueOf(fields, mask).toString() + "\n";
    }

    protected String messageType() {
        return "ERROR";
    }

}
