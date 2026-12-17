package eapli.aisafe.app.user.atcClientApp.presentation;

import eapli.aisafe.app.user.atcClientApp.application.ATCProxyAircraftController;
import eapli.aisafe.app.user.atcClientApp.application.ATCProxyFlightRouteController;
import eapli.aisafe.app.user.atcClientApp.application.ATCProxyPilotController;
import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;
import eapli.framework.actions.menu.Menu;
import eapli.framework.actions.menu.MenuItem;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.ExitWithMessageAction;
import eapli.framework.presentation.console.menu.MenuItemRenderer;
import eapli.framework.presentation.console.menu.MenuRenderer;
import eapli.framework.presentation.console.menu.VerticalMenuRenderer;

public class ATCMainMenu extends AbstractUI {

    private static final int EXIT_OPTION = 0;
    private static final int ADD_AIRCRAFT_OPTION = 1;
    private static final int DECOMMISSION_AIRCRAFT_OPTION = 2;
    private static final int LIST_FLEET_OPTION = 3;
    private static final int CREATE_FLIGHT_ROUTE_OPTION = 4;
    private static final int ADD_PILOT_OPTION = 5;
    private static final int LIST_PILOTS_OPTION = 6;
    private static final int DEACTIVATE_PILOT_OPTION = 7;

    private final ATCClient client;
    private boolean running = true;

    public ATCMainMenu(ATCClient client) {
        this.client = client;
    }

    @Override
    public boolean show() {
        drawFormTitle();
        return doShow();
    }

    @Override
    protected boolean doShow() {
        while (running) {
            final Menu menu = buildMainMenu();
            final MenuRenderer renderer = new VerticalMenuRenderer(menu, MenuItemRenderer.DEFAULT);
            renderer.render();
        }
        return true;
    }

    private Menu buildMainMenu() {
        final Menu mainMenu = new Menu();

        ATCProxyAircraftController aircraftController = new ATCProxyAircraftController(client);
        ATCProxyFlightRouteController routeController = new ATCProxyFlightRouteController(client);
        ATCProxyPilotController pilotController = new ATCProxyPilotController(client);

        mainMenu.addItem(ADD_AIRCRAFT_OPTION, "Add Aircraft", new AddAircraftUI(aircraftController)::show);
        mainMenu.addItem(DECOMMISSION_AIRCRAFT_OPTION, "Decommission Aircraft", new DecommissionAircraftUI(aircraftController)::show);
        mainMenu.addItem(LIST_FLEET_OPTION, "List Aircraft Fleet", new ListAircraftFleetUI(aircraftController)::show);
        mainMenu.addItem(CREATE_FLIGHT_ROUTE_OPTION, "Create Flight Route", new CreateFlightRouteUI(routeController)::show);
        mainMenu.addItem(ADD_PILOT_OPTION, "Add Pilot", new AddPilotUI(pilotController)::show);
        mainMenu.addItem(LIST_PILOTS_OPTION, "List Pilots Roster", new ListPilotsRosterUI(pilotController)::show);
        mainMenu.addItem(DEACTIVATE_PILOT_OPTION, "Deactivate Pilot", new DeactivatePilotUI(pilotController)::show);

        mainMenu.addItem(MenuItem.separator("--------------"));
        mainMenu.addItem(EXIT_OPTION, "Logout & Exit", () -> {
            try {
                client.send("LOGOUT");
                String response = client.receive();
                System.out.println(response);
            } catch (Exception e) {
                System.out.println("Error during logout: " + e.getMessage());
            }
            running = false;
            return true;
        });

        return mainMenu;
    }

    @Override
    public String headline() {
        return "AiSafe ATC Collaborator App";
    }
}
