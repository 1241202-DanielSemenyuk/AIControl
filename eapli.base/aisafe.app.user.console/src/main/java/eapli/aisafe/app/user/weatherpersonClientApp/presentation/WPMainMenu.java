package eapli.aisafe.app.user.weatherpersonClientApp.presentation;

import eapli.aisafe.app.user.weatherpersonClientApp.application.ImportBulkWeatherDataController;
import eapli.aisafe.app.user.weatherpersonClientApp.application.ConsultWeatherDataController;
import eapli.aisafe.app.user.weatherpersonClientApp.application.RegisterWeatherDataController;
import eapli.aisafe.app.user.weatherpersonClientApp.tcp.WPClient;
import eapli.framework.actions.menu.Menu;
import eapli.framework.actions.menu.MenuItem;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.ExitWithMessageAction;
import eapli.framework.presentation.console.menu.MenuItemRenderer;
import eapli.framework.presentation.console.menu.MenuRenderer;
import eapli.framework.presentation.console.menu.VerticalMenuRenderer;

public class WPMainMenu extends AbstractUI {

    private static final int EXIT_OPTION = 0;
    private static final int REGISTER_WEATHER_DATA_OPTION = 1;
    private static final int CONSULT_WEATHER_DATA_OPTION = 2;
    private static final int IMPORT_BULK_WEATHER_DATA_OPTION = 3;

    private final WPClient client;

    public WPMainMenu(final WPClient client) {
        this.client = client;
    }

    @Override
    public boolean show() {
        drawFormTitle();
        return doShow();
    }

    @Override
    protected boolean doShow() {
        final MenuRenderer renderer = new VerticalMenuRenderer(buildMainMenu(), MenuItemRenderer.DEFAULT);
        return renderer.render();
    }

    private Menu buildMainMenu() {
        final RegisterWeatherDataController registerController =
                new RegisterWeatherDataController(client);
        final ConsultWeatherDataController consultController =
                new ConsultWeatherDataController(client);
        final ImportBulkWeatherDataController bulkController = new ImportBulkWeatherDataController(client);
        final Menu menu = new Menu();

        menu.addItem(REGISTER_WEATHER_DATA_OPTION, "Register Weather Data",
                new RegisterWeatherDataUI(registerController)::show);
        menu.addItem(CONSULT_WEATHER_DATA_OPTION, "Consult Weather Data",
                new ConsultWeatherDataUI(consultController)::show);
        menu.addItem(IMPORT_BULK_WEATHER_DATA_OPTION, "Import Bulk Weather Data",
                new ImportBulkWeatherDataUI(bulkController)::show);
        menu.addItem(MenuItem.separator("--------------"));
        menu.addItem(EXIT_OPTION, "Logout & Exit", () -> {
            try {
                client.send("LOGOUT");
                String response = client.receive();
                System.out.println(response);
            } catch (Exception e) {
                System.out.println("Error during logout: " + e.getMessage());
            }
            return true;
        });

        return menu;
    }

    @Override
    public String headline() {
        return "AiSafe Weather Person App";
    }
}
