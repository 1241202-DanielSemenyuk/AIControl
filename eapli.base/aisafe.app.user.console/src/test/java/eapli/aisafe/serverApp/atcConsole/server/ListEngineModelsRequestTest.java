package eapli.aisafe.serverApp.atcConsole.server;

import eapli.aisafe.app.user.server.atcConsole.server.ListEngineModelsRequest;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class ListEngineModelsRequestTest {

    // ── Bad-request tests ────────────────────────────────────────────────────

    @Test
    public void ensureMissingModelIdReturnsBadRequest() {
        final String response = new ListEngineModelsRequest("LIST_ENGINE_MODELS", new String[0]).execute();

        assertTrue(response.startsWith("BAD_REQUEST:"));
        assertTrue(response.contains("Aircraft Model ID is required"));
    }

    @Test
    public void ensureNonNumericModelIdReturnsServerError() {
        // Parsing "notanumber" as a Long throws NumberFormatException → caught → SERVER_ERROR
        final String response = new ListEngineModelsRequest("LIST_ENGINE_MODELS",
                new String[]{"notanumber"}).execute();

        assertTrue(response.startsWith("SERVER_ERROR:"));
    }
}
