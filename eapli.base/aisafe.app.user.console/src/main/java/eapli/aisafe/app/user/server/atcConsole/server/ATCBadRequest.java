package eapli.aisafe.app.user.server.atcConsole.server;

import eapli.aisafe.app.user.server.server.BaseErrorRequest;

public class ATCBadRequest extends BaseErrorRequest {


    public ATCBadRequest(final String request, final String errorDescription) {
        super(request, errorDescription);
    }

    @Override
    protected String messageType() {
        return "BAD_REQUEST";
    }
}

