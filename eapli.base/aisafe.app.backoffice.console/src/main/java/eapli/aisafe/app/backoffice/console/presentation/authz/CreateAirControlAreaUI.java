package eapli.aisafe.app.backoffice.console.presentation.authz;
import eapli.aisafe.aircontrolareamanagement.DTO.CoordinateInputDTO;
import eapli.aisafe.aircontrolareamanagement.application.RegisterAirControlAreaController;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.ArrayList;
import java.util.List;

/**
 * UI for creating a new Air Control Area.
 */
public class CreateAirControlAreaUI extends AbstractUI {

    private final RegisterAirControlAreaController controller =
            new RegisterAirControlAreaController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());

    @Override
    protected boolean doShow() {
        final List<CoordinateInputDTO> coordinates = new ArrayList<>();

        System.out.println("Please enter exactly 4 coordinates for the Air Control Area boundaries.");

        for (int i = 1; i <= 4; i++) {
            System.out.printf("\nCoordinate #%d:\n", i);
            final double lat = Console.readDouble("Latitude: ");
            final double lon = Console.readDouble("Longitude: ");
            final double ele = 1.1; // Default value

            coordinates.add(new CoordinateInputDTO(lat, lon, ele));
        }

        try {
            final boolean success = this.controller.registerAirControlArea(coordinates);
            if (success) {
                System.out.println("\nAir Control Area successfully registered.");
            } else {
                System.out.println("\nError: The area could not be registered. It might overlap with an existing area.");
            }
        } catch (final Exception e) {
            System.out.println("\nAn unexpected error occurred: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Create Air Control Area";
    }
}