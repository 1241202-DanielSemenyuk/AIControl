package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.aisafe.aircraft.DTO.AircraftDTO;
import eapli.aisafe.aircraft.application.DecommissionAircraftController;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.List;
import java.util.Optional;

/**
 * UI for decommissioning an aircraft.
 */
public class DecommissionAircraftUI extends AbstractUI {

	private final DecommissionAircraftController controller =
			new DecommissionAircraftController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());

	@Override
	protected boolean doShow() {

		final List<AircraftDTO> aircrafts = (List<AircraftDTO>) controller.getAircraftsPerCompany();

		if (aircrafts.isEmpty()) {
			System.out.println("No aircrafts found!");
			return false;
		}

		int cont = 1;
		System.out.printf("%-6s%-20s%-15s%n", "Nº:", "Registration", "Status");
		for (AircraftDTO a : aircrafts) {
			System.out.printf("%-6d%-20s%-15s%n", cont++, a.aircraftRegistration, a.operationalStatus);
		}

		final int option = Console.readInteger("Select aircraft to decommission (0 to cancel): ");
		if (option > 0 && option <= aircrafts.size()) {
			AircraftDTO selected = aircrafts.get(option - 1);
			try {
				if (controller.decommissionAircraft(selected)) {
					System.out.println("Aircraft successfully decommissioned.");
				} else {
					System.out.println("Error: Aircraft has pending flights.");
				}
			} catch (Exception e) {
				System.out.println("An error occurred: " + e.getMessage());
			}
		}

		return false;
	}

	@Override
	public String headline() {
		return "Decommission Aircraft";
	}
}
