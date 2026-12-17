package eapli.aisafe.atcClient.application;

import eapli.aisafe.app.user.atcClientApp.application.ATCProxyAuthController;
import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ATCProxyAuthControllerTest {

    private ATCClient client;
    private ATCProxyAuthController controller;

    @Before
    public void setUp() {
        client = mock(ATCClient.class);
        controller = new ATCProxyAuthController(client);
    }

    @Test
    public void ensureAuthenticateReturnsTrueOnSuccess() throws IOException {
        // Arrange
        String username = "atc.collaborator";
        String password = "Password1";
        when(client.receive()).thenReturn("SUCCESS: Authenticated as atc.collaborator");

        // Act
        boolean result = controller.authenticate(username, password);

        // Assert
        assertTrue(result);
        verify(client).send("ATC_AUTH," + username + "," + password);
    }

    @Test
    public void ensureAuthenticateReturnsFalseOnFailure() throws IOException {
        // Arrange
        String username = "atc.collaborator";
        String password = "wrongPassword";
        when(client.receive()).thenReturn("ERROR: Invalid credentials");

        // Act
        boolean result = controller.authenticate(username, password);

        // Assert
        assertFalse(result);
        verify(client).send("ATC_AUTH," + username + "," + password);
    }

    @Test
    public void ensureAuthenticateReturnsFalseOnIOException() throws IOException {
        // Arrange
        String username = "atc.collaborator";
        String password = "Password1";
        doThrow(new IOException("Connection reset")).when(client).send(anyString());

        // Act
        boolean result = controller.authenticate(username, password);

        // Assert
        assertFalse(result);
    }

    @Test
    public void ensureAuthenticateReturnsFalseOnNullResponse() throws IOException {
        // Arrange
        String username = "atc.collaborator";
        String password = "Password1";
        when(client.receive()).thenReturn(null);

        // Act
        boolean result = controller.authenticate(username, password);

        // Assert
        assertFalse(result);
    }
}
