package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.aisafe.consultweatherdata.application.ConsultWeatherDataController;
import eapli.aisafe.consultweatherdata.dto.AirControlAreaDTO;
import eapli.aisafe.consultweatherdata.dto.WeatherDataDTO;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ConsultWeatherDataUI extends AbstractUI {

    final ConsultWeatherDataController controller = new ConsultWeatherDataController(
            AuthzRegistry.authorizationService(),
            PersistenceContext.repositories());

    @Override
    protected boolean doShow() {

        final List<AirControlAreaDTO> areas = controller.getAirControlAreas();
        displayAirControlAreas(areas);
        if (areas.isEmpty()) {
            return false;
        }
        final LocalDate day = readDay();

        final Long areaCode = Console.readLong("Air Control Area code: ");

        try {
            final List<WeatherDataDTO> records = controller.consultWeatherData(day, areaCode);
            displayWeatherData(records);
        } catch (final Exception e) {
            System.out.println("Unable to consult weather data: " + e.getMessage());
        }

        return false;
    }

    private void displayAirControlAreas(final List<AirControlAreaDTO> areas) {
        if (areas.isEmpty()) {
            System.out.println("No Air Control Areas available.");
            return;
        }

        System.out.println();
        System.out.println("Available Air Control Areas");
        System.out.printf("%-6s %-24s %-12s%n", "#", "Name", "Area Code");
        System.out.println("------------------------------------------------");
        for (int i = 0; i < areas.size(); i++) {
            final AirControlAreaDTO area = areas.get(i);
            System.out.printf("%-6d %-24s %-12d%n", i + 1, area.name, area.areaCode);
        }
        System.out.println();
    }

    private LocalDate readDay() {
        while (true) {
            final String rawDate = Console.readLine("Day (yyyy-MM-dd): ");

            if (rawDate == null || rawDate.trim().isEmpty()) {
                System.out.println("Day is mandatory.");
                continue;
            }

            try {
                return LocalDate.parse(rawDate.trim());
            } catch (final DateTimeParseException e) {
                System.out.println("Invalid day format. Please use yyyy-MM-dd.");
            }
        }
    }

    private void displayWeatherData(final List<WeatherDataDTO> records) {
        if (records.isEmpty()) {
            System.out.println("No weather data found for the selected day and air control area.");
            return;
        }

        System.out.println();
        System.out.println("Weather Data Records");
        System.out.println("-----------------------------------------------------------------------------------------------");
        System.out.printf("%-8s %-12s %-10s %-12s %-14s %-22s %-22s %-18s%n",
                "ID", "Day", "ACA", "Wind Speed", "Wind Direction",
                "Latitude Range", "Longitude Range", "Elevation Range");
        System.out.println("-----------------------------------------------------------------------------------------------");

        for (final WeatherDataDTO record : records) {
            System.out.printf("%-8s %-12s %-10s %-12.2f %-14.2f %-22s %-22s %-18s%n",
                    record.weatherDataId,
                    record.day,
                    record.areaCode,
                    record.windSpeed,
                    record.windDirection,
                    range(record.minLatitude, record.maxLatitude),
                    range(record.minLongitude, record.maxLongitude),
                    range(record.minElevation, record.maxElevation));
        }
        System.out.println("-----------------------------------------------------------------------------------------------");
    }

    private String range(final double min, final double max) {
        return String.format("%.6f..%.6f", min, max);
    }

    @Override
    public String headline() {
        return "Consult Weather Data";
    }
}
