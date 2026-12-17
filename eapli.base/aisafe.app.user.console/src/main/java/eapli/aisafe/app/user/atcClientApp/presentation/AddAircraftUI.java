package eapli.aisafe.app.user.atcClientApp.presentation;

import eapli.aisafe.app.user.atcClientApp.DTO.AircraftProxyDTO;
import eapli.aisafe.app.user.atcClientApp.application.ATCProxyAircraftController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class AddAircraftUI extends AbstractUI {
    private final ATCProxyAircraftController controller;

    public AddAircraftUI(ATCProxyAircraftController controller) {
        this.controller = controller;
    }

    @Override
    protected boolean doShow() {
        try {
            final String registration = Console.readLine("Aircraft Registration (e.g., CS-TPA): ");

            System.out.println("\n--- Cabin Configuration ---");
            final int firstClass = Console.readInteger("Number of First Class seats: ");
            final int businessClass = Console.readInteger("Number of Business Class seats: ");
            final int economyClass = Console.readInteger("Number of Economy Class seats: ");

            String mfgDateStr = null;
            while (mfgDateStr == null) {
                try {
                    final String dateStr = Console.readLine("Manufacturing Date (YYYY-MM-DD): ");
                    LocalDate.parse(dateStr); // validate format
                    mfgDateStr = dateStr;
                } catch (DateTimeParseException e) {
                    System.out.println("Invalid date format. Please use YYYY-MM-DD.");
                }
            }

            // 1. Select Aircraft Model
            final List<String> modelStrings = controller.getAircraftModels();
            if (modelStrings == null || modelStrings.isEmpty()) {
                System.out.println("No Aircraft Models available.");
                return false;
            }
            final List<AircraftModelItem> modelItems = new ArrayList<>();
            for (String s : modelStrings) {
                String[] parts = s.split(",");
                modelItems.add(new AircraftModelItem(Long.parseLong(parts[0]), parts[1], parts[2], parts[3]));
            }

            final SelectWidget<AircraftModelItem> modelSelector = new SelectWidget<>("Available Aircraft Models", modelItems);
            modelSelector.show();
            final AircraftModelItem selectedModel = modelSelector.selectedElement();

            if (selectedModel == null) {
                System.out.println("Aircraft Model selection is mandatory. Operation cancelled.");
                return false;
            }

            // 2. Select Engine Model
            final List<String> engineStrings = controller.getEngineModels(selectedModel.id);
            if (engineStrings == null || engineStrings.isEmpty()) {
                System.out.println("No compatible engines found for this model.");
                return false;
            }
            final List<EngineModelItem> engineItems = new ArrayList<>();
            for (String s : engineStrings) {
                String[] parts = s.split(",");
                engineItems.add(new EngineModelItem(Long.parseLong(parts[0]), parts[1], parts[2]));
            }

            final SelectWidget<EngineModelItem> engineSelector = new SelectWidget<>("Compatible Engine Models", engineItems);
            engineSelector.show();
            final EngineModelItem selectedEngine = engineSelector.selectedElement();

            if (selectedEngine == null) {
                System.out.println("Engine Model selection is mandatory. Operation cancelled.");
                return false;
            }

            // 3. Select Country
            final List<String> countryStrings = controller.getCountries();
            if (countryStrings == null || countryStrings.isEmpty()) {
                System.out.println("No countries available.");
                return false;
            }
            final List<CountryItem> countryItems = new ArrayList<>();
            for (String s : countryStrings) {
                String[] parts = s.split(",");
                countryItems.add(new CountryItem(Long.parseLong(parts[0]), parts[1]));
            }

            final SelectWidget<CountryItem> countrySelector = new SelectWidget<>("Available Countries", countryItems);
            countrySelector.show();
            final CountryItem selectedCountry = countrySelector.selectedElement();

            if (selectedCountry == null) {
                System.out.println("Country selection is mandatory. Operation cancelled.");
                return false;
            }

            AircraftProxyDTO aircraftProxyDTO = new AircraftProxyDTO(registration, firstClass, businessClass, economyClass,
                    mfgDateStr, selectedModel.name, selectedModel.manufacturerName, selectedEngine.name, selectedEngine.manufacturerName, selectedCountry.name);

            String result = controller.addAircraft(aircraftProxyDTO);
            System.out.println(result);

        } catch (Exception e) {
            System.out.println("\nError: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Add Aircraft to Fleet";
    }

    private static class AircraftModelItem {
        final Long id;
        final String name;
        final String manufacturerId;
        final String manufacturerName;

        AircraftModelItem(Long id, String name, String manufacturerId, String manufacturerName) {
            this.id = id;
            this.name = name;
            this.manufacturerId = manufacturerId;
            this.manufacturerName = manufacturerName;
        }

        @Override
        public String toString() {
            return String.format("%s (Maker: %s)", name, manufacturerName);
        }
    }

    private static class EngineModelItem {
        final Long id;
        final String name;
        final String manufacturerName;

        EngineModelItem(Long id, String name, String manufacturerName) {
            this.id = id;
            this.name = name;
            this.manufacturerName = manufacturerName;
        }

        @Override
        public String toString() {
            return String.format("%s (Maker: %s)", name, manufacturerName);
        }
    }

    private static class CountryItem {
        final Long id;
        final String name;

        CountryItem(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
