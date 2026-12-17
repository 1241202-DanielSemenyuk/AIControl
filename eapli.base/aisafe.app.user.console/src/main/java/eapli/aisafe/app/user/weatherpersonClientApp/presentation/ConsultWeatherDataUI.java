package eapli.aisafe.app.user.weatherpersonClientApp.presentation;

import eapli.aisafe.app.user.weatherpersonClientApp.DTO.AirControlAreaDTO;
import eapli.aisafe.app.user.weatherpersonClientApp.DTO.WeatherDataDTO;
import eapli.aisafe.app.user.weatherpersonClientApp.application.ConsultWeatherDataController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ConsultWeatherDataUI extends AbstractUI {

    private final ConsultWeatherDataController controller;

    public ConsultWeatherDataUI(final ConsultWeatherDataController controller) {
        this.controller = controller;
    }

    @Override
    protected boolean doShow() {
        final List<AirControlAreaDTO> areas;
        try {
            areas = controller.getAirControlAreas();
        } catch (final IllegalArgumentException | IllegalStateException e) {
            System.out.println("Unable to list air control areas: " + e.getMessage());
            return false;
        }

        displayAirControlAreas(areas);
        if (areas.isEmpty()) {
            return false;
        }

        final Long areaCode = Console.readLong("Air Control Area code: ");
        final LocalDate day = readDay();

        try {
            displayWeatherData(controller.consultWeatherData(day, areaCode));
        } catch (final IllegalArgumentException | IllegalStateException e) {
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
        System.out.printf("%-12s %-24s%n", "Area Code", "Name");
        System.out.println("-------------------------------------");
        for (final AirControlAreaDTO area : areas) {
            System.out.printf("%-12d %-24s%n", area.areaCode, area.name);
        }
        System.out.println();
    }

    private LocalDate readDay() {
        while (true) {
            final String rawDate = Console.readLine("Day (yyyy-MM-dd): ");
            try {
                return LocalDate.parse(rawDate == null ? "" : rawDate.trim());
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
