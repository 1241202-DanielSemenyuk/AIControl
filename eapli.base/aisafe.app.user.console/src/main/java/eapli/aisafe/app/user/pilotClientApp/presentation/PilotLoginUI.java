package eapli.aisafe.app.user.pilotClientApp.presentation;

import eapli.aisafe.app.user.pilotClientApp.application.PilotProxyAuthController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class PilotLoginUI extends AbstractUI {

    private final PilotProxyAuthController authController;

    public PilotLoginUI(PilotProxyAuthController authController) {
        this.authController = authController;
    }

    @Override
    protected boolean doShow() {
        System.out.println("--- Pilot Login ---");
        final String username = Console.readLine("Username: ");
        final String password = Console.readLine("Password: ");

        if (authController.authenticate(username, password)) {
            System.out.println("Login successful!");
            return true;
        } else {
            System.out.println("Login failed. Please check your credentials and role.");
            return false;
        }
    }

    @Override
    public String headline() {
        return "Pilot Login";
    }
}
