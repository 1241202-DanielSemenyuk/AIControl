package eapli.aisafe.app.user.atcClientApp.application;

import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;

import java.io.IOException;

public class ATCProxyAuthController {
    private final ATCClient client;

    public ATCProxyAuthController(ATCClient client) {
        this.client = client;
    }

    public boolean authenticate(String username, String password) {
        try {
            client.send("ATC_AUTH," + username + "," + password);
            String response = client.receive();
            return response != null && response.startsWith("SUCCESS:");
        } catch (IOException e) {
            System.err.println("Error during authentication: " + e.getMessage());
            return false;
        }
    }
}
