package eapli.aisafe.app.user.weatherpersonClientApp.presentation;

import eapli.aisafe.app.user.weatherpersonClientApp.application.AuthController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class WPLoginUI extends AbstractUI {

    private static final int MAX_ATTEMPTS = 3;

    private final AuthController authController;

    public WPLoginUI(final AuthController authController) {
        this.authController = authController;
    }

    @Override
    protected boolean doShow() {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            final String username = Console.readNonEmptyLine("Username:", "Please provide a username.");
            final String password = Console.readLine("Password:");

            if (authController.authenticate(username, password)) {
                return true;
            }

            System.out.printf("Wrong username or password. You have %d attempts left.%n%n",
                    MAX_ATTEMPTS - attempt);
        }

        System.out.println("Unable to authenticate. Check your connection or credentials.");
        return false;
    }

    @Override
    public String headline() {
        return "Remote Weather Person Login";
    }
}
