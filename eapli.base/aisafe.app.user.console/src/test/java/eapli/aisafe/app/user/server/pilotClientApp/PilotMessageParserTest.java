package eapli.aisafe.app.user.server.pilotClientApp;

import eapli.aisafe.app.user.server.atcConsole.server.ATCBadRequest;
import eapli.aisafe.app.user.server.server.ClientContext;
import eapli.aisafe.app.user.server.server.CommonAuthRequest;
import eapli.aisafe.app.user.server.server.CommonLogoutRequest;
import eapli.aisafe.app.user.server.server.ProtocolRequest;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class PilotMessageParserTest {

    private PilotMessageParser parser;
    private ClientContext dummyContext;

    @Before
    public void setUp() {
        parser = new PilotMessageParser();
        dummyContext = new ClientContext("127.0.0.1", 1234);
    }

    @Test
    public void testParseEmptyInputReturnsBadRequest() {
        ProtocolRequest req = parser.parse("", dummyContext);
        assertTrue(req instanceof ATCBadRequest);
    }

    @Test
    public void testParseNullInputReturnsBadRequest() {
        ProtocolRequest req = parser.parse(null, dummyContext);
        assertTrue(req instanceof ATCBadRequest);
    }

    @Test
    public void testParseAuthReturnsCommonAuthRequest() {
        ProtocolRequest req = parser.parse("PILOT_AUTH,user,pass", dummyContext);
        assertTrue(req instanceof CommonAuthRequest);
    }

    @Test
    public void testParseLogoutReturnsCommonLogoutRequest() {
        ProtocolRequest req = parser.parse("LOGOUT", dummyContext);
        assertTrue(req instanceof CommonLogoutRequest);
    }

    @Test
    public void testParseGetPendingFlightsReturnsCorrectRequest() {
        ProtocolRequest req = parser.parse("GET_PENDING_FLIGHTS", dummyContext);
        assertTrue(req instanceof GetPendingFlightsRequest);
    }

    @Test
    public void testParseTestFlightPlanReturnsCorrectRequest() {
        ProtocolRequest req = parser.parse("TEST_FLIGHT_PLAN,FLIGHT1,PLAN1", dummyContext);
        assertTrue(req instanceof TestFlightPlanRequest);
    }

    @Test
    public void testParseUnknownCommandReturnsBadRequest() {
        ProtocolRequest req = parser.parse("MAKE_COFFEE,now", dummyContext);
        assertTrue(req instanceof ATCBadRequest);
    }
}
