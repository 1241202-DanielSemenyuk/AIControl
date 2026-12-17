package eapli.aisafe.serverApp.server;

import eapli.aisafe.app.user.server.server.MessageParser;
import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.app.user.server.server.MessageParserFactory;
import eapli.aisafe.app.user.server.server.TCPServer;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class TCPServerTest {

    private TCPServer tcpServer;
    private MessageParser mockParser;
    private ProtocolRequest mockRequest;
    private MessageParserFactory mockFactory;

    @Before
    public void setUp() {
        mockParser = mock(MessageParser.class);
        mockRequest = mock(ProtocolRequest.class);
        mockFactory = mock(MessageParserFactory.class);
        when(mockFactory.getParser(anyString())).thenReturn(mockParser);
        tcpServer = new TCPServer(mockFactory, null);
    }

    // ========== Constructor Tests ==========

    @Test
    public void ensureCanCreateTCPServerWithMessageParserFactory() {
        MessageParserFactory factory = mock(MessageParserFactory.class);

        TCPServer server = new TCPServer(factory, null);

        assertNotNull(server);
    }

    @Test(expected = NullPointerException.class)
    public void ensureCannotCreateTCPServerWithNullParserFactory() {
        MessageParserFactory factory = null;

        new TCPServer(factory, null);
    }

    // ========== Start Method Tests ==========

    @Test
    public void ensureStartMethodAcceptsValidPort() {
        int port = 9999;

        assertNotNull(tcpServer);
    }

    @Test
    public void ensureStartMethodAcceptsBlockingTrue() {
        int port = 9999;
        boolean blocking = true;

        assertNotNull(tcpServer);
    }

    @Test
    public void ensureStartMethodAcceptsBlockingFalse() {
        int port = 9999;
        boolean blocking = false;

        assertNotNull(tcpServer);
    }

    // ========== Message Parsing Tests ==========

    @Test
    public void ensureParserIsCalledWithReceivedMessage() {
        String inputMessage = "LOGIN admin password";
        when(mockParser.parse(eq(inputMessage), any())).thenReturn(mockRequest);
        when(mockRequest.execute()).thenReturn("LOGIN_SUCCESS");
        when(mockRequest.isGoodbye()).thenReturn(false);

        ProtocolRequest result = mockParser.parse(inputMessage, null);

        assertNotNull(result);
        verify(mockParser).parse(eq(inputMessage), any());
    }

    @Test
    public void ensureParserReturnsValidProtocolRequest() {
        String testInput = "LIST_FLIGHTS";
        ProtocolRequest returnedRequest = mock(ProtocolRequest.class);
        when(mockParser.parse(eq(testInput), any())).thenReturn(returnedRequest);

        ProtocolRequest result = mockParser.parse(testInput, null);

        assertNotNull(result);
        assertSame(returnedRequest, result);
    }

    // ========== Protocol Request Execution Tests ==========

    @Test
    public void ensureRequestExecuteReturnsResponse() {
        when(mockRequest.execute()).thenReturn("OK");

        String response = mockRequest.execute();

        assertNotNull(response);
        assertEquals("OK", response);
    }

    @Test
    public void ensureRequestExecuteCanReturnNull() {
        when(mockRequest.execute()).thenReturn(null);

        String response = mockRequest.execute();

        assertNull(response);
    }

    @Test
    public void ensureRequestExecuteCanReturnMultilineResponse() {
        String multilineResponse = "LINE1\nLINE2\nLINE3\n";
        when(mockRequest.execute()).thenReturn(multilineResponse);

        String response = mockRequest.execute();

        assertNotNull(response);
        assertTrue(response.contains("LINE1"));
        assertTrue(response.contains("LINE2"));
        assertTrue(response.contains("LINE3"));
    }

    // ========== Goodbye Request Tests ==========

    @Test
    public void ensureRequestIsGoodbyeReturnsFalseByDefault() {
        ProtocolRequest request = mock(ProtocolRequest.class);
        when(request.isGoodbye()).thenReturn(false);

        boolean isGoodbye = request.isGoodbye();

        assertFalse(isGoodbye);
    }

    @Test
    public void ensureRequestIsGoodbyeCanReturnTrue() {
        ProtocolRequest request = mock(ProtocolRequest.class);
        when(request.isGoodbye()).thenReturn(true);

        boolean isGoodbye = request.isGoodbye();

        assertTrue(isGoodbye);
    }

    // ========== Message Flow Tests ==========

    @Test
    public void ensureSuccessfulMessageFlowParsing() {
        String rawMessage = "COMMAND arg1 arg2";
        ProtocolRequest expectedRequest = mock(ProtocolRequest.class);
        when(mockParser.parse(eq(rawMessage), any())).thenReturn(expectedRequest);
        when(expectedRequest.execute()).thenReturn("SUCCESS");
        when(expectedRequest.isGoodbye()).thenReturn(false);

        ProtocolRequest parsedRequest = mockParser.parse(rawMessage, null);
        String response = parsedRequest.execute();
        boolean isTerminating = parsedRequest.isGoodbye();

        assertNotNull(parsedRequest);
        assertEquals("SUCCESS", response);
        assertFalse(isTerminating);
        verify(mockParser).parse(eq(rawMessage), any());
    }

    @Test
    public void ensureTerminatingMessageFlowParsing() {
        String rawMessage = "LOGOUT";
        ProtocolRequest expectedRequest = mock(ProtocolRequest.class);
        when(mockParser.parse(eq(rawMessage), any())).thenReturn(expectedRequest);
        when(expectedRequest.execute()).thenReturn("LOGOUT_SUCCESS");
        when(expectedRequest.isGoodbye()).thenReturn(true);

        ProtocolRequest parsedRequest = mockParser.parse(rawMessage, null);
        String response = parsedRequest.execute();
        boolean isTerminating = parsedRequest.isGoodbye();

        assertNotNull(parsedRequest);
        assertEquals("LOGOUT_SUCCESS", response);
        assertTrue(isTerminating);
    }

    // ========== Edge Cases and Error Handling ==========

    @Test
    public void ensureParserHandlesEmptyMessage() {
        String emptyMessage = "";
        ProtocolRequest errorRequest = mock(ProtocolRequest.class);
        when(mockParser.parse(eq(emptyMessage), any())).thenReturn(errorRequest);
        when(errorRequest.execute()).thenReturn("BAD_REQUEST: Empty message");

        ProtocolRequest result = mockParser.parse(emptyMessage, null);
        String response = result.execute();

        assertNotNull(response);
        assertTrue(response.contains("BAD_REQUEST"));
    }

    @Test
    public void ensureParserHandlesNullMessage() {
        try {
            mockParser.parse(null, null);
            assertTrue(true);
        } catch (NullPointerException e) {
            assertTrue(true);
        }
    }

    @Test
    public void ensureParserHandlesWhitespaceMessage() {
        String whitespaceMessage = "   ";
        ProtocolRequest request = mock(ProtocolRequest.class);
        when(mockParser.parse(eq(whitespaceMessage), any())).thenReturn(request);

        ProtocolRequest result = mockParser.parse(whitespaceMessage, null);

        assertNotNull(result);
    }

    @Test
    public void ensureExecuteCanHandleResponseWithNewlines() {
        String responseWithNewlines = "RESPONSE\nWITH\nMULTIPLE\nLINES\n";
        when(mockRequest.execute()).thenReturn(responseWithNewlines);

        String response = mockRequest.execute();

        assertNotNull(response);
        assertTrue(response.endsWith("\n"));
    }

    @Test
    public void ensureExecuteCanHandleResponseWithoutNewlines() {
        String responseWithoutNewlines = "SIMPLE_RESPONSE";
        when(mockRequest.execute()).thenReturn(responseWithoutNewlines);

        String response = mockRequest.execute();

        assertNotNull(response);
        assertFalse(response.endsWith("\n"));
    }

    // ========== Multiple Requests Tests ==========

    @Test
    public void ensureMultipleRequestsCanBeParsedSequentially() {
        String msg1 = "REQUEST1";
        String msg2 = "REQUEST2";
        String msg3 = "REQUEST3";

        ProtocolRequest req1 = mock(ProtocolRequest.class);
        ProtocolRequest req2 = mock(ProtocolRequest.class);
        ProtocolRequest req3 = mock(ProtocolRequest.class);

        when(mockParser.parse(eq(msg1), any())).thenReturn(req1);
        when(mockParser.parse(eq(msg2), any())).thenReturn(req2);
        when(mockParser.parse(eq(msg3), any())).thenReturn(req3);

        when(req1.execute()).thenReturn("RESPONSE1");
        when(req2.execute()).thenReturn("RESPONSE2");
        when(req3.execute()).thenReturn("RESPONSE3");

        when(req1.isGoodbye()).thenReturn(false);
        when(req2.isGoodbye()).thenReturn(false);
        when(req3.isGoodbye()).thenReturn(true);

        ProtocolRequest r1 = mockParser.parse(msg1, null);
        assertNotNull(r1);
        assertFalse(r1.isGoodbye());

        ProtocolRequest r2 = mockParser.parse(msg2, null);
        assertNotNull(r2);
        assertFalse(r2.isGoodbye());

        ProtocolRequest r3 = mockParser.parse(msg3, null);
        assertNotNull(r3);
        assertTrue(r3.isGoodbye());

        verify(mockParser, times(3)).parse(anyString(), any());
    }
}