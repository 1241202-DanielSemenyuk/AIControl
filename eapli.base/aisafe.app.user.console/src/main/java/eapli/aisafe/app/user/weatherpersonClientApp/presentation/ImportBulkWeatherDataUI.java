package eapli.aisafe.app.user.weatherpersonClientApp.presentation;

import eapli.aisafe.app.user.weatherpersonClientApp.application.ImportBulkWeatherDataController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class ImportBulkWeatherDataUI extends AbstractUI {

    private final ImportBulkWeatherDataController controller;

    public ImportBulkWeatherDataUI(final ImportBulkWeatherDataController controller) {
        this.controller = controller;
    }

    @Override
    protected boolean doShow() {
        final String filePath = Console.readNonEmptyLine(
                "Weather data file path (.csv or .xlsx): ",
                "Please provide a weather data file path.");

        System.out.println(controller.importWeatherData(filePath));
        return false;
    }

    @Override
    public String headline() {
        return "Import Bulk Weather Data";
    }
}
