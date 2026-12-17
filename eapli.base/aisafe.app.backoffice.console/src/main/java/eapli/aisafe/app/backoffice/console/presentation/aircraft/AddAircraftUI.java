package eapli.aisafe.app.backoffice.console.presentation.aircraft;

import eapli.aisafe.aircraft.application.AddAircraftController;
import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;


public class AddAircraftUI extends AbstractUI {

    private final AddAircraftController controller = new AddAircraftController();

    @Override
    protected boolean doShow() {
        try {
            final String registration = Console.readLine("Aircraft Registration (e.g., CS-TPA): ");

            System.out.println("\n--- Cabin Configuration ---");
            final int firstClass = Console.readInteger("Number of First Class seats: ");
            final int businessClass = Console.readInteger("Number of Business Class seats: ");
            final int economyClass = Console.readInteger("Number of Economy Class seats: ");

            LocalDate mfgDate = null;
            while (mfgDate == null) {
                try {
                    final String dateStr = Console.readLine("Manufacturing Date (YYYY-MM-DD): ");
                    mfgDate = LocalDate.parse(dateStr);
                } catch (DateTimeParseException e) {
                    System.out.println("Invalid date format. Please use YYYY-MM-DD.");
                }
            }

            // 1. Select Aircraft Model
            final Iterable<AircraftModel> models = controller.getAvailableModels();
            final SelectWidget<AircraftModel> modelSelector = new SelectWidget<>("Available Aircraft Models", models);
            modelSelector.show();
            final AircraftModel selectedModel = modelSelector.selectedElement();

            if (selectedModel == null) {
                System.out.println("Aircraft Model selection is mandatory. Operation cancelled.");
                return false;
            }

            // 2. Select Engine Model (Dynamically Filtered by Aircraft Model)
            final Iterable<EngineModel> compatibleEngines = controller.getCompatibleEnginesForModel(selectedModel);
            final SelectWidget<EngineModel> engineSelector = new SelectWidget<>("Compatible Engine Models", compatibleEngines);
            engineSelector.show();
            final EngineModel selectedEngine = engineSelector.selectedElement();

            if (selectedEngine == null) {
                System.out.println("Engine Model selection is mandatory. Operation cancelled.");
                return false;
            }

            // 3. Select Country
            final Iterable<Country> countries = controller.getAvailableCountries();
            final SelectWidget<Country> countrySelector = new SelectWidget<>("Available Countries", countries);
            countrySelector.show();
            final Country selectedCountry = countrySelector.selectedElement();

            if (selectedCountry == null) {
                System.out.println("Country selection is mandatory. Operation cancelled.");
                return false;
            }

            // Submit to the Application Controller
            controller.addAircraft(registration, firstClass, businessClass, economyClass, mfgDate,
                    selectedModel, selectedEngine, selectedCountry);

            System.out.println("\nSuccess: Aircraft successfully added to the company's fleet!");

        } catch (final IntegrityViolationException e) {
            System.out.println("\nError: An aircraft with that registration already exists in the system (AC3).");
        } catch (final IllegalArgumentException | IllegalStateException e) {
            System.out.println("\nError: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Add Aircraft to Fleet";
    }
}