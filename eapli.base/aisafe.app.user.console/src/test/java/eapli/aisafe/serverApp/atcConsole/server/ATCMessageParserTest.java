package eapli.aisafe.serverApp.atcConsole.server;

import eapli.aisafe.app.user.server.atcConsole.server.ATCMessageParser;
import eapli.aisafe.app.user.server.atcConsole.server.ListAircraftModelsRequest;
import eapli.aisafe.app.user.server.server.ProtocolRequest;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ATCMessageParserTest {

    @Test
    public void ensureUnknownCommandReturnsBadRequest() {
        final String response = new ATCMessageParser().parse("UNKNOWN_COMMAND", null).execute();

        assertEquals("BAD_REQUEST,\"UNKNOWN_COMMAND\",\"Unknown command: UNKNOWN_COMMAND\"\n", response);
    }

    @Test
    public void ensureListAircraftModelsIsParsedIntoSpecificRequest() {
        final ProtocolRequest subject = new ATCMessageParser().parse("LIST_AIRCRAFT_MODELS", null);

        assertTrue(subject instanceof ListAircraftModelsRequest);
    }

    @Test
    public void ensureListPilotsIsParsedIntoSpecificRequest() {
        final ProtocolRequest subject = new ATCMessageParser().parse("LIST_PILOTS", null);
 
        assertTrue(subject instanceof eapli.aisafe.app.user.server.atcConsole.server.ListPilotsRequest);
    }

    @Test
    public void ensureGetActivePilotsIsParsedIntoSpecificRequest() {
        final ProtocolRequest subject = new ATCMessageParser().parse("GET_ACTIVE_PILOTS", null);
 
        assertTrue(subject instanceof eapli.aisafe.app.user.server.atcConsole.server.GetActivePilotsRequest);
    }

    @Test
    public void ensureDeactivatePilotIsParsedIntoSpecificRequest() {
        final ProtocolRequest subject = new ATCMessageParser().parse("DEACTIVATE_PILOT", null);
 
        assertTrue(subject instanceof eapli.aisafe.app.user.server.atcConsole.server.DeactivatePilotRequest);
    }
}
