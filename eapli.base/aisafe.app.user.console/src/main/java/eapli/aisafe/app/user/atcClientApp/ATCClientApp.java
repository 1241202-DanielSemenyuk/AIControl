package eapli.aisafe.app.user.atcClientApp;

import eapli.aisafe.app.user.atcClientApp.application.ATCProxyAuthController;
import eapli.aisafe.app.user.atcClientApp.presentation.ATCLoginUI;
import eapli.aisafe.app.user.atcClientApp.presentation.ATCMainMenu;
import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;
import eapli.aisafe.Application;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public final class ATCClientApp {
    private static final Logger LOGGER = LoggerFactory.getLogger(ATCClientApp.class);

    private ATCClientApp() {
    }

    public static void main(final String[] args) {
        System.out.println("=====================================");
        System.out.println("AiSafe ATC Collaborator Client App");
        System.out.println("=====================================");

        String host = Application.settings().getServerAppSendIp();
        int port = Application.settings().getServerAppSendPort();

        if (args.length > 0) {
            host = args[0];
        }
        if (args.length > 1) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                LOGGER.warn("Invalid port provided, using default port {}", Application.settings().getServerAppSendPort());
            }
        }

        final ATCClient client = new ATCClient(host, port);

        try {
            System.out.println("Connecting to " + host + ":" + port + "...");
            client.connect();
            System.out.println("Connected.");

            ATCProxyAuthController authController = new ATCProxyAuthController(client);
            ATCLoginUI loginUI = new ATCLoginUI(authController);

            while (true) {
                if (loginUI.show()) {
                    new ATCMainMenu(client).mainLoop();
                }
                
                System.out.println("1. Login Again");
                System.out.println("0. Exit");
                System.out.print("Option: ");
                try {
                    int option = Integer.parseInt(new java.util.Scanner(System.in).nextLine());
                    if (option == 0) {
                        break;
                    }
                } catch (Exception e) {
                    break;
                }
            }

            client.disconnect();
            System.out.println("Disconnected. Bye.");
        } catch (IOException e) {
            System.err.println("Could not connect to server: " + e.getMessage());
            System.exit(1);
        }
    }
}
