package eapli.aisafe.app.user.weatherpersonClientApp;

import eapli.aisafe.Application;
import eapli.aisafe.app.user.weatherpersonClientApp.application.AuthController;
import eapli.aisafe.app.user.weatherpersonClientApp.presentation.WPLoginUI;
import eapli.aisafe.app.user.weatherpersonClientApp.presentation.WPMainMenu;
import eapli.aisafe.app.user.weatherpersonClientApp.tcp.WPClient;
import eapli.aisafe.Application;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public final class WeatherPersonClientApp {

    private static final Logger LOGGER = LoggerFactory.getLogger(WeatherPersonClientApp.class);

    private WeatherPersonClientApp() {
    }

    public static void main(final String[] args) {
        System.out.println("=====================================");
        System.out.println("AiSafe Weather Person Client App");
        System.out.println("=====================================");

        final String host = args.length > 0 ? args[0] : Application.settings().getServerAppSendIp();
        final int port = parsePort(args);

        try (WPClient client = new WPClient(host, port)) {
            System.out.println("Connecting to " + host + ":" + port + "...");
            client.connect();
            System.out.println("Connected.");

            final AuthController authController = new AuthController(client);
            WPLoginUI loginUI = new WPLoginUI(authController);

            while (true) {
                if (loginUI.show()) {
                    new WPMainMenu(client).mainLoop();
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
        } catch (final IOException | IllegalArgumentException e) {
            System.err.println("Could not use the remote server: " + e.getMessage());
        }
    }

    private static int parsePort(final String[] args) {
        if (args.length < 2) {
            return Application.settings().getServerAppSendPort();
        }

        try {
            return Integer.parseInt(args[1]);
        } catch (final NumberFormatException e) {
            LOGGER.warn("Invalid port provided, using default port {}", Application.settings().getServerAppSendPort());
            return Application.settings().getServerAppSendPort();
        }
    }
}
