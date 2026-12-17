package eapli.aisafe.pilotmanagement.application.dto;

import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;

public class AircraftModelDTO {
    public final Long id;
    public final String modelName;
    public final String manufacturerName;

    public AircraftModelDTO(Long id, String modelName, String manufacturerName) {
        this.id = id;
        this.modelName = modelName;
        this.manufacturerName = manufacturerName;
    }

    public static AircraftModelDTO from(AircraftModel model) {
        return new AircraftModelDTO(
            model.identity(),
            model.modelName().toString(),
            model.manufacturer().name().toString()
        );
    }

    @Override
    public String toString() {
        return modelName + " (" + manufacturerName + ")";
    }
}
