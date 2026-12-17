package eapli.aisafe.serverApp.atcConsole.server;

import eapli.aisafe.app.user.server.server.UnknownRequest;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class UnknownRequestTest {

    @Test
    public void ensureUnknownRequestFormatsCsvResponse() {
        final String response = new UnknownRequest("WHATEVER").execute();

        assertEquals("UNKNOWN_REQUEST,\"WHATEVER\",\"Unknown command\"\n", response);
    }
}
