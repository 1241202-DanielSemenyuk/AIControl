package eapli.aisafe.serverApp.atcConsole.server;

import eapli.aisafe.app.user.server.server.CommonAuthRequest;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AuthRequestTest {

    @Test
    public void ensureMissingCredentialsReturnsBadRequest() {
        final String response = new CommonAuthRequest("ATC_AUTH", new String[0], null, null, null).execute();

        assertEquals("BAD_REQUEST: ATC_AUTH - Usage: ATC_AUTH,<username>,<password>\n", response);
    }
}
