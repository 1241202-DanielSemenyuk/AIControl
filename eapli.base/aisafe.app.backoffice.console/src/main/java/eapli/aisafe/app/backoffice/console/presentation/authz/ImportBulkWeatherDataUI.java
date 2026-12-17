package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.importbulkweatherdata.application.ImportBulkWeatherDataController;
import eapli.aisafe.importbulkweatherdata.factory.WeatherDataImportFactory;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class ImportBulkWeatherDataUI extends AbstractUI {

    private final ImportBulkWeatherDataController controller =
            new ImportBulkWeatherDataController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());

    @Override
    protected boolean doShow() {
        final String filePath = Console.readLine("Insert the path to the weather data " +
                "file (" + WeatherDataImportFactory.supportedFileExtensions() + "): ");

        try {

            final int numRecords = controller.importWeatherData(filePath);
            System.out.println("Import finished. Records saved: " + numRecords);

        } catch (final Exception e) {

            System.out.println("Import failed: " + e.getMessage());

        }

        return false;
    }

    @Override
    public String headline() {
        return "Import bulk weather data";
    }
}

