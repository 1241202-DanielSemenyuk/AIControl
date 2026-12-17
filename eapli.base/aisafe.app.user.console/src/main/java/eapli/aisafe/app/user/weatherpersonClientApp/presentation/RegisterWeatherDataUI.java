package eapli.aisafe.app.user.weatherpersonClientApp.presentation;

import eapli.aisafe.app.user.weatherpersonClientApp.application.RegisterWeatherDataController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class RegisterWeatherDataUI extends AbstractUI {

    private final RegisterWeatherDataController controller;

    public RegisterWeatherDataUI(final RegisterWeatherDataController controller) {
        this.controller = controller;
    }

    @Override
    protected boolean doShow() {
        final Long areaCode = Console.readLong("Air Control Area code: ");
        final double lat1 = Console.readDouble("Bottom left latitude: ");
        final double lon1 = Console.readDouble("Bottom left longitude: ");
        final double lat2 = Console.readDouble("Top right latitude: ");
        final double lon2 = Console.readDouble("Top right longitude: ");
        final double windSpeed = Console.readDouble("Wind speed (m/s): ");
        final double windDirection = Console.readDouble("Wind direction (degrees): ");
        final LocalDate date = readWeatherDataDate();

        final String response = controller.registerWeatherData(
                windSpeed, windDirection, date, areaCode, lat1, lon1, lat2, lon2);
        System.out.println(response);
        return false;
    }

    private LocalDate readWeatherDataDate() {
        while (true) {
            final String rawDate = Console.readLine("Date (yyyy-MM-dd): ");
            try {
                final LocalDate date = LocalDate.parse(rawDate == null ? "" : rawDate.trim());
                if (date.isAfter(LocalDate.now())) {
                    System.out.println("Date cannot be in the future.");
                    continue;
                }
                return date;
            } catch (final DateTimeParseException e) {
                System.out.println("Invalid date format. Please use yyyy-MM-dd.");
            }
        }
    }

    @Override
    public String headline() {
        return "Register Weather Data";
    }
}
