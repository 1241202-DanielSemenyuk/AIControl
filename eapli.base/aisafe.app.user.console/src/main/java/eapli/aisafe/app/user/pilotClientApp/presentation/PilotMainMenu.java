package eapli.aisafe.app.user.pilotClientApp.presentation;

import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;
import eapli.framework.actions.menu.Menu;
import eapli.framework.actions.menu.MenuItem;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.menu.MenuItemRenderer;
import eapli.framework.presentation.console.menu.MenuRenderer;
import eapli.framework.presentation.console.menu.VerticalMenuRenderer;
import eapli.aisafe.app.user.pilotClientApp.application.PilotProxyFlightController;
import eapli.aisafe.app.user.pilotClientApp.application.PilotProxyConsultController;
import eapli.aisafe.app.user.pilotClientApp.application.PilotProxyInsertController;

public class PilotMainMenu extends AbstractUI {

    private static final int EXIT_OPTION = 0;
    private static final int CREATE_FLIGHT_PLAN_OPTION = 1;
    private static final int CREATE_FLIGHT_PLAN_FROM_FILE_OPTION = 2;
    private static final int CONSULT_WEATHER_DATA_OPTION = 3;
    private static final int INSERT_WEATHER_DATA_OPTION = 4;
    private static final int TEST_FLIGHT_PLAN_OPTION = 5;

    private final ATCClient client;

    public PilotMainMenu(ATCClient client) {
        this.client = client;
    }

    @Override
    public boolean show() {
        drawFormTitle();
        return doShow();
    }

    @Override
    protected boolean doShow() {
        final Menu menu = buildMainMenu();
        final MenuRenderer renderer = new VerticalMenuRenderer(menu, MenuItemRenderer.DEFAULT);
        return renderer.render();
    }

    private Menu buildMainMenu() {
        final Menu mainMenu = new Menu();

        PilotProxyFlightController flightController = new PilotProxyFlightController(client);
        PilotProxyConsultController consultController = new PilotProxyConsultController(client);
        PilotProxyInsertController insertController = new PilotProxyInsertController(client);

        mainMenu.addItem(CREATE_FLIGHT_PLAN_OPTION, "Create Flight Plan", new ProxyCreateFlightPlanUI(flightController)::show);
        mainMenu.addItem(CREATE_FLIGHT_PLAN_FROM_FILE_OPTION, "Create Flight Plan From File", new ProxyCreateFlightPlanFromFileUI(flightController)::show);
        mainMenu.addItem(CONSULT_WEATHER_DATA_OPTION, "Consult Weather Data", new ProxyConsultWeatherDataUI(consultController)::show);
        mainMenu.addItem(INSERT_WEATHER_DATA_OPTION, "Insert Weather Data in Flight Plan", new ProxyInsertWeatherDataUI(flightController, consultController, insertController)::show);
        mainMenu.addItem(TEST_FLIGHT_PLAN_OPTION, "Test/Validate Flight Plan", new ProxyTestFlightPlanUI(flightController)::show);

        mainMenu.addItem(MenuItem.separator("--------------"));
        mainMenu.addItem(EXIT_OPTION, "Logout & Exit", () -> {
            try {
                client.send("LOGOUT");
                String response = client.receive();
                System.out.println(response);
            } catch (Exception e) {
                System.out.println("Error during logout: " + e.getMessage());
            }
            return true;
        });

        return mainMenu;
    }

    @Override
    public String headline() {
        return "AiSafe Pilot App";
    }
}
