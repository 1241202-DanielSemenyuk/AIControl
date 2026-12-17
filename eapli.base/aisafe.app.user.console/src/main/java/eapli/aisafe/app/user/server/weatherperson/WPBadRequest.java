package eapli.aisafe.app.user.server.weatherperson;

import eapli.aisafe.app.user.server.server.BaseErrorRequest;

public class WPBadRequest extends BaseErrorRequest {


    public WPBadRequest(final String request, final String errorDescription) {
        super(request, errorDescription);
    }

    @Override
    protected String messageType() {
        return "BAD_REQUEST";
    }
}

