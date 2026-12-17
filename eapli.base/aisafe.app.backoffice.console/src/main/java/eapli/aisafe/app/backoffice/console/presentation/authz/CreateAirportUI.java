package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.airportmanagement.application.CreateAirportController;
import eapli.aisafe.countrymanagement.domain.Country;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.io.util.Console;

public class CreateAirportUI extends AbstractUI {

    private final CreateAirportController theController = new CreateAirportController();

    @Override
    protected boolean doShow() {
        System.out.println("Enter the new Airport data:");

        // List available Air Control Areas first so the user can choose an ACA before filling the form
        System.out.println("\n--- Available Air Control Areas ---");
        Iterable<AirControlArea> areas;
        try {
            areas = theController.getAvailableAirControlAreas();
        } catch (Exception e) {
            System.out.println("\n*** Could not retrieve Air Control Areas: " + e.getMessage() + " ***\n");
            return false;
        }

        int count = 0;
        for (AirControlArea aca : areas) {
            count++;
            if (aca.boundaries() != null) {
                System.out.printf("ID: %d | lat:[%.4f..%.4f] lon:[%.4f..%.4f]\n",
                        aca.identity(), aca.boundaries().minLatitude(), aca.boundaries().maxLatitude(),
                        aca.boundaries().minLongitude(), aca.boundaries().maxLongitude());
            } else {
                System.out.printf("ID: %d | Boundaries: (not defined)\n", aca.identity());
            }
        }

        if (count == 0) {
            System.out.println("No Air Control Areas available. Please create one first.\n");
            return false;
        }

        System.out.println("-----------------------------------");
        final Long areaId = Console.readLong("Associated Air Control Area ID:");

        // Now collect the rest of the fields
        final String name = readValidName();
        final String iata = readValidIata();
        final String icao = readValidIcao();

        final Long countryId = readValidCountryId();
        final String townName = readValidTown(countryId);

        // Added geographic limits to guide the user
        final double[] coordinates = readValidCoordinates();
        final double latitude = coordinates[0];
        final double longitude = coordinates[1];
        final double elevation = coordinates[2];

        try {
            this.theController.createAirport(name, iata, icao, latitude, longitude, elevation, townName, countryId, areaId);
            System.out.println("\n»»» Airport successfully created! «««\n");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("\n*** Validation Error: " + e.getMessage() + " ***\n");
        } catch (Exception e) {
            System.out.println("\n*** An unexpected error occurred: " + e.getMessage() + " ***\n");
        }
        return false;
    }

    private String readValidName() {
        while (true) {
            final String name = Console.readLine("Airport Name:");
            try {
                theController.validateAirportName(name);
                return name;
            } catch (IllegalArgumentException e) {
                System.out.println("*** " + e.getMessage() + " ***");
            }
        }
    }

    private Long readValidCountryId() {
        while (true) {
            System.out.println("\n--- Available Countries ---");
            int count = 0;
            for (final Country country : theController.getAvailableCountries()) {
                count++;
                System.out.printf("ID: %d | %s (%s)%n",
                        country.identity(),
                        country.name(),
                        country.ituCode());
            }

            if (count == 0) {
                throw new IllegalStateException("No countries available. Please bootstrap countries first.");
            }

            final Long countryId = Console.readLong("Chosen Country ID:");
            try {
                theController.validateCountryId(countryId);
                return countryId;
            } catch (IllegalArgumentException e) {
                System.out.println("*** " + e.getMessage() + " ***");
            }
        }
    }

    private String readValidTown(final Long countryId) {
        while (true) {
            final String townName = Console.readLine("Town Name:");
            try {
                theController.validateTown(townName, countryId);
                return townName;
            } catch (IllegalArgumentException e) {
                System.out.println("*** " + e.getMessage() + " ***");
            }
        }
    }

    private double[] readValidCoordinates() {
        while (true) {
            final double latitude = Console.readDouble("Latitude [-90 to 90]:");
            final double longitude = Console.readDouble("Longitude [-180 to 180]:");
            final double elevation = Console.readDouble("Elevation (meters above sea level):");
            try {
                theController.validateCoordinates(latitude, longitude, elevation);
                return new double[]{latitude, longitude, elevation};
            } catch (IllegalArgumentException e) {
                System.out.println("*** " + e.getMessage() + " ***");
            }
        }
    }

    private String readValidIata() {
        while (true) {
            final String iata = Console.readLine("IATA Code (3 letters):");
            try {
                theController.validateIata(iata);
                return iata;
            } catch (IllegalArgumentException e) {
                System.out.println("*** " + e.getMessage() + " ***");
            }
        }
    }

    private String readValidIcao() {
        while (true) {
            final String icao = Console.readLine("ICAO Code (4 letters):");
            try {
                theController.validateIcao(icao);
                return icao;
            } catch (IllegalArgumentException e) {
                System.out.println("*** " + e.getMessage() + " ***");
            }
        }
    }

    @Override
    public String headline() {
        return "Register New Airport";
    }
}

