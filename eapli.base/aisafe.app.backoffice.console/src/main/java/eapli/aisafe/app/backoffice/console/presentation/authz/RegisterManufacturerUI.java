package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.manufacturermanagement.application.RegisterManufacturerController;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.ArrayList;
import java.util.List;

public class RegisterManufacturerUI extends AbstractUI {

    private final RegisterManufacturerController controller;

    public RegisterManufacturerUI() {
        this(new RegisterManufacturerController(AuthzRegistry.authorizationService(), PersistenceContext.repositories()));
    }

    RegisterManufacturerUI(final RegisterManufacturerController controller) {
        this.controller = controller;
    }

    @Override
    protected boolean doShow() {
        final List<String> countryNames = new ArrayList<>();
        try {
            for (Country c : controller.getCountries()) {
                countryNames.add(c.name().toString());
            }
        } catch (Exception e) {
            System.out.println("Could not load countries: " + e.getMessage());
            return false;
        }

        if (countryNames.isEmpty()) {
            System.out.println("No countries available. Bootstrap countries first.");
            return false;
        }

        final String name = Console.readLine("Manufacturer name: ");
        printCountryOptions(countryNames);
        final int selected = readCountryOption(countryNames.size());
        final String countryName = countryNames.get(selected - 1);

        try {
            controller.registerManufacturer(name, countryName);
            System.out.println("\nManufacturer successfully registered.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("\nValidation Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\nUnexpected error: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Register Manufacturer";
    }

    private int readCountryOption(final int maxOption) {
        while (true) {
            final int option = Console.readInteger("Choose country option: ");
            if (option >= 1 && option <= maxOption) {
                return option;
            }
            System.out.println("Invalid option.");
        }
    }

    private void printCountryOptions(final List<String> countryNames) {
        System.out.println("\n--- Available Countries ---");
        final int columns = 3;
        final int colWidth = 18;
        for (int i = 0; i < countryNames.size(); i++) {
            System.out.printf("%-" + colWidth + "s", "[" + (i + 1) + "] " + countryNames.get(i));
            if ((i + 1) % columns == 0 || i + 1 == countryNames.size()) {
                System.out.println();
            }
        }
        System.out.println("---------------------------\n");
    }
}
