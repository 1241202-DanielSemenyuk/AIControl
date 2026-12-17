package eapli.aisafe.registeraircraftmodel.DTO;

public class AircraftModelDTO {

    public final String modelName;
    public final String manufacturerName;

    public AircraftModelDTO(String modelName, String manufacturerName) {
        this.modelName = modelName;
        this.manufacturerName = manufacturerName;
    }
}
