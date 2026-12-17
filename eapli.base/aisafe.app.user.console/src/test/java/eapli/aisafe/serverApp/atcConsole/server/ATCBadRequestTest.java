package eapli.aisafe.serverApp.atcConsole.server;

import eapli.aisafe.app.user.server.atcConsole.server.ATCBadRequest;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ATCBadRequestTest {

    @Test
    public void ensureBadRequestFormatsCsvResponse() {
        final String response = new ATCBadRequest("LIST_AIRCRAFT_MODELS", "Unknown command").execute();

        assertEquals("BAD_REQUEST,\"LIST_AIRCRAFT_MODELS\",\"Unknown command\"\n", response);
    }
}
