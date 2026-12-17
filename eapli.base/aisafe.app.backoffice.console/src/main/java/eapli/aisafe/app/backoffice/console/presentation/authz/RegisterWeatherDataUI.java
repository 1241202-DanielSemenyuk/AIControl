package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.registerweatherdata.DTO.AirControlAreaDTO;
import eapli.aisafe.registerweatherdata.application.RegisterWeatherDataController;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class RegisterWeatherDataUI extends AbstractUI {

    private final RegisterWeatherDataController controller =
            new RegisterWeatherDataController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());

    @Override
    protected boolean doShow() {
        final List<AirControlAreaDTO> acaDTO = controller.getAirControlAreas();

        if (acaDTO.isEmpty()) {
            System.out.println("No Air Control Areas available..");
            return false;
        }

        final AirControlAreaDTO selectedACA = selectAirControlArea(acaDTO);
        double lat1 = Console.readDouble("Bottom left latitude");
        double lon1 = Console.readDouble("Bottom left longitude");
        double lat2 = Console.readDouble("Top right latitude");
        double lon2 = Console.readDouble("Top right longitude");
        double windSpeed = Console.readDouble("Wind Speed (m/s)");
        double windDir = Console.readDouble("Wind Direction (degrees)");
        LocalDate date = readWeatherDataDate();

        if (controller.registerWeatherData(windSpeed, windDir, date, selectedACA, lat1, lon1, lat2, lon2)) {
            System.out.println("Weather data registered successfully!");
        } else {
            System.out.println("Failed to register weather data.");
        }

        return false;
    }

    private AirControlAreaDTO selectAirControlArea(final List<AirControlAreaDTO> areas) {
        while (true) {
            System.out.println("\n=== Select an Air Control Area ===");
            for (int i = 0; i < areas.size(); i++) {
                System.out.println((i + 1) + ". Area Code: " + areas.get(i).areaCode);
            }

            final int option = Console.readInteger("Choose option");
            if (option >= 1 && option <= areas.size()) {
                return areas.get(option - 1);
            }

            System.out.println("Invalid option. Please select a valid Air Control Area.");
        }
    }

    private LocalDate readWeatherDataDate() {
        while (true) {
            final String rawDate = Console.readLine("Date (yyyy-MM-dd)");

            if (rawDate == null || rawDate.trim().isEmpty()) {
                System.out.println("Date is mandatory. Please enter a valid date.");
                continue;
            }

            try {
                final LocalDate date = LocalDate.parse(rawDate.trim());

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
