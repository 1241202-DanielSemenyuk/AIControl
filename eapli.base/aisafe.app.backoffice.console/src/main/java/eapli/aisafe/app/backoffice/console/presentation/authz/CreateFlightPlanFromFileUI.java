package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.aisafe.flight.application.CreateFlightPlanFromFileController;
import eapli.aisafe.flight.domain.FlightPlanContent;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class CreateFlightPlanFromFileUI extends AbstractUI {

    private final CreateFlightPlanFromFileController theController = new CreateFlightPlanFromFileController(
            AuthzRegistry.authorizationService(), PersistenceContext.repositories());

    @Override
    protected boolean doShow() {
        System.out.println("--- Create Flight Plan From File ---");

        final String aircraftRegistration = Console.readLine("Aircraft Registration:");
        final String filePathStr = Console.readLine("File Path:");

        try {
            Path filePath = Paths.get(filePathStr);
            String fileContent = Files.readString(filePath);

            System.out.println("\nSelect Flight Plan Content Type:");
            Iterable<FlightPlanContent.Type> types = theController.getFlightPlanTypes();
            int i = 1;
            FlightPlanContent.Type[] typesArray = new FlightPlanContent.Type[10];
            for (FlightPlanContent.Type t : types) {
                System.out.println(i + ". " + t);
                typesArray[i - 1] = t;
                i++;
            }
            int typeChoice = Console.readInteger("Select Type (1-" + (i - 1) + "): ");
            FlightPlanContent.Type selectedType = typesArray[typeChoice - 1];

            theController.createFlightPlanFromFile(aircraftRegistration, fileContent, selectedType);
            System.out.println("Flight Plan created and saved successfully from file!");

        } catch (final IllegalArgumentException e) {
            System.out.println("Validation error: " + e.getMessage());
        } catch (final Exception e) {
            System.out.println("An error occurred during import: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Create Flight Plan From File";
    }
}
