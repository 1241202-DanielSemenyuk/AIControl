package eapli.aisafe.app.user.atcClientApp.presentation;

import eapli.aisafe.app.user.atcClientApp.application.ATCProxyAuthController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class ATCLoginUI extends AbstractUI {
    private final ATCProxyAuthController authController;
    private static final int DEFAULT_MAX_ATTEMPTS = 3;

    public ATCLoginUI(ATCProxyAuthController authController) {
        this.authController = authController;
    }

    @Override
    protected boolean doShow() {
        var attempt = 1;
        while (attempt <= DEFAULT_MAX_ATTEMPTS) {
            final String userName = Console.readNonEmptyLine("Username:", "Please provide a username");
            final String password = Console.readLine("Password:");

            if (authController.authenticate(userName, password)) {
                return true;
            }
            System.out.printf("Wrong username or password. You have %d attempts left.%n%n",
                    DEFAULT_MAX_ATTEMPTS - attempt);
            attempt++;
        }
        System.out.println("Sorry, we are unable to authenticate you. Please check your connection or credentials.");
        return false;
    }

    @Override
    public String headline() {
        return "Remote ATC Login";
    }
}
