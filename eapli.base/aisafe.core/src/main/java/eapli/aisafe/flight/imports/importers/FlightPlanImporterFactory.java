package eapli.aisafe.flight.imports.importers;

import eapli.aisafe.flight.domain.FlightPlanContent;

public class FlightPlanImporterFactory {

    public static FlightPlanImporter getImporter(FlightPlanContent.Type type) {
        if (type == FlightPlanContent.Type.JSON) {
            return new JsonFlightPlanImporter();
        } else if (type == FlightPlanContent.Type.XML) {
            return new XmlFlightPlanImporter();
        }
        throw new UnsupportedOperationException("Unsupported import type: " + type);
    }
}
