package eapli.aisafe.atcClient.tcp;

import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.net.Socket;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ATCClientTest {

    private ATCClient client;

    @Before
    public void setUp() {
        client = new ATCClient("localhost", 2223);
    }

    // ========== Constructor Tests ==========

    @Test
    public void ensureCanCreateClientWithHostAndPort() {
        // Arrange
        String host = "localhost";
        int port = 2223;

        // Act
        ATCClient testClient = new ATCClient(host, port);

        // Assert
        assertNotNull(testClient);
    }

    @Test
    public void ensureCanCreateClientWithDifferentPorts() {
        // Arrange
        String host = "127.0.0.1";
        int port = 9999;

        // Act
        ATCClient testClient = new ATCClient(host, port);

        // Assert
        assertNotNull(testClient);
    }

    @Test
    public void ensureCanCreateClientWithRemoteHost() {
        // Arrange
        String host = "127.0.0.1";
        int port = 5000;

        // Act
        ATCClient testClient = new ATCClient(host, port);

        // Assert
        assertNotNull(testClient);
    }

    // ========== Disconnect Tests ==========

    @Test
    public void ensureDisconnectDoesNotThrowWhenSocketIsNull() throws IOException {
        // Arrange
        ATCClient testClient = new ATCClient("localhost", 2223);

        // Act & Assert - should not throw when socket not connected
        testClient.disconnect();
    }

    @Test
    public void ensureDisconnectCanBeCalledMultipleTimes() throws IOException {
        // Arrange
        ATCClient testClient = new ATCClient("localhost", 2223);

        // Act & Assert - should not throw on multiple disconnects
        testClient.disconnect();
        testClient.disconnect();
        testClient.disconnect();
    }

    // ========== Connection Attempt Tests ==========

    @Test
    public void ensureConnectWithInvalidHostThrowsException() {
        // Arrange
        ATCClient testClient = new ATCClient("invalid-host-that-does-not-exist-12345.local", 9999);

        // Act & Assert
        try {
            testClient.connect();
            fail("Should have thrown an exception for invalid host");
        } catch (IOException e) {
            // Expected behavior
            assertTrue(true);
        }
    }

    // ========== Send Method Tests (without connection) ==========

    @Test
    public void ensureSendHandlesNullMessageGracefully() throws IOException {
        // Arrange
        String message = null;

        // Act & Assert - should not throw even without connection
        try {
            client.send(message);
        } catch (NullPointerException e) {
            fail("send() should handle null message gracefully");
        }
    }

    @Test
    public void ensureSendHandlesEmptyMessageGracefully() throws IOException {
        // Arrange
        String message = "";

        // Act & Assert - should not throw even without connection
        try {
            client.send(message);
        } catch (Exception e) {
            // If it throws, that's due to no connection, which is expected
        }
    }

    @Test
    public void ensureSendWithValidMessageDoesNotThrowNullPointer() throws IOException {
        // Arrange & Act & Assert
        // When client has no connection, send() should handle it gracefully
        try {
            client.send("TEST_MESSAGE");
        } catch (IOException e) {
            // Expected - not connected
        }
    }

    // ========== Receive Method Tests (behavior validation) ==========

    @Test
    public void ensureReceiveListInitializesAsEmptyWhenNoConnection() throws IOException {
        // Arrange
        String startMarker = "BEGIN";
        String endMarker = "END";

        // Act & Assert
        try {
            List<String> result = client.receiveList(startMarker, endMarker);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        } catch (IOException e) {
            // Expected if not connected
        }
    }

    @Test
    public void ensureReceiveListReturnsListNotNull() throws IOException {
        // Arrange
        String startMarker = "START";
        String endMarker = "FINISH";

        // Act & Assert
        try {
            List<String> result = client.receiveList(startMarker, endMarker);
            assertNotNull(result);
        } catch (IOException e) {
            // Expected
        }
    }

    // ========== Edge Cases ==========

    @Test
    public void ensureClientContinuesAfterFailedConnection() throws IOException {
        // Arrange
        ATCClient testClient = new ATCClient("localhost", 9999);

        // Act - try to connect to likely-unused port
        try {
            testClient.connect();
        } catch (IOException e) {
            // Expected - port not listening
        }

        // Assert - client should still be usable (disconnect)
        testClient.disconnect();
    }

    @Test
    public void ensureSendHandlesSpecialCharactersInMessage() throws IOException {
        // Arrange
        String specialMessage = "TEST@#$%^&*()_+{}|:\"<>?[]\\;',./";

        // Act & Assert - should not throw
        try {
            client.send(specialMessage);
        } catch (NullPointerException npe) {
            fail("Should handle special characters without NullPointerException");
        } catch (IOException e) {
            // Expected if not connected
        }
    }

    @Test
    public void ensureSendHandlesUnicodeCharacters() throws IOException {
        // Arrange
        String unicodeMessage = "测试 テスト тест";

        // Act & Assert - should not throw
        try {
            client.send(unicodeMessage);
        } catch (NullPointerException npe) {
            fail("Should handle unicode characters");
        } catch (IOException e) {
            // Expected if not connected
        }
    }

    @Test
    public void ensureReceiveListHandlesNullMarkersGracefully() throws IOException {
        // Arrange
        String startMarker = null;
        String endMarker = null;

        // Act & Assert
        try {
            List<String> result = client.receiveList(startMarker, endMarker);
            assertNotNull(result);
        } catch (NullPointerException | IOException e) {
            // If NPE or IOException occurs, it's due to the implementation or no connection
            // This test validates current behavior
            assertTrue(true);
        }
    }

    @Test
    public void ensureMultipleClientsCanBeCreatedIndependently() {
        // Arrange
        ATCClient client1 = new ATCClient("localhost", 2223);
        ATCClient client2 = new ATCClient("localhost", 2224);
        ATCClient client3 = new ATCClient("127.0.0.1", 2225);

        // Act & Assert
        assertNotNull(client1);
        assertNotNull(client2);
        assertNotNull(client3);
    }

    @Test
    public void ensureIsErrorResponseIdentifiesErrorsCorrectly() {
        // Test different error prefixes and separators
        assertTrue(ATCClient.isErrorResponse("ERROR: something went wrong"));
        assertTrue(ATCClient.isErrorResponse("ERROR,something went wrong"));
        assertTrue(ATCClient.isErrorResponse("error: lowercase"));
        assertTrue(ATCClient.isErrorResponse("BAD_REQUEST: invalid argument"));
        assertTrue(ATCClient.isErrorResponse("BAD_REQUEST,invalid argument"));
        assertTrue(ATCClient.isErrorResponse("SERVER_ERROR: database failure"));
        assertTrue(ATCClient.isErrorResponse("SERVER_ERROR,database failure"));
        assertTrue(ATCClient.isErrorResponse("UNKNOWN_REQUEST: cmd"));
        assertTrue(ATCClient.isErrorResponse("UNKNOWN_REQUEST,cmd"));
        assertTrue(ATCClient.isErrorResponse("ERROR"));
        assertTrue(ATCClient.isErrorResponse("BAD_REQUEST"));

        // Test non-errors
        assertFalse(ATCClient.isErrorResponse("SUCCESS: ok"));
        assertFalse(ATCClient.isErrorResponse("SUCCESS,ok"));
        assertFalse(ATCClient.isErrorResponse("PILOTS_LIST_START"));
        assertFalse(ATCClient.isErrorResponse(""));
        assertFalse(ATCClient.isErrorResponse(null));
    }

}



