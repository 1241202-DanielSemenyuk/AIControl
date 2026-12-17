package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.aisafe.airtransportcompany.DTO.AirTransportCompanyDTO;
import eapli.aisafe.airtransportcompany.application.AirTransportCompanyController;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

/**
 * UI for registering a new Air Transport Company.
 */
public class RegisterAirTransportCompanyUI extends AbstractUI {

    private final AirTransportCompanyController controller =
            new AirTransportCompanyController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());

    @Override
    protected boolean doShow() {
        System.out.println("Please enter the details for the new Air Transport Company.");

        final String name = Console.readLine("Company Name: ");
        final String iata = Console.readLine("IATA Code (2 characters): ");
        final String icao = Console.readLine("ICAO Code (3 characters): ");

        try {
            final AirTransportCompanyDTO dto = new AirTransportCompanyDTO(name, iata, icao);

            final boolean success = this.controller.registerAirTransportCompany(dto);

            if (success) {
                System.out.println("\nAir Transport Company successfully registered.");
            } else {
                System.out.println("\nError: The company could not be registered. It might already exist (Duplicate Name, IATA, or ICAO code).");
            }
        } catch (final IllegalArgumentException e) {
            System.out.println("\nValidation Error: " + e.getMessage());
        } catch (final Exception e) {
            System.out.println("\nAn unexpected error occurred: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Register Air Transport Company";
    }
}