package eapli.aisafe.flight.imports.importers;

import eapli.aisafe.flight.imports.dto.FlightPlanDTO;

public interface FlightPlanImporter {
    FlightPlanDTO importPlan(String fileContent);
}
