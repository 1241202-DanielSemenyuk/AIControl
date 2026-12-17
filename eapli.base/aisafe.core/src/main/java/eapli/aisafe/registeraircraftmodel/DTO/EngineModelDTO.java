package eapli.aisafe.registeraircraftmodel.DTO;

public class EngineModelDTO {

    public final Long id;
    public final Long manufacturerID;
    public final String name;
    public final String motorType;

    public EngineModelDTO(Long id, Long manufacturerID, String name, String motorType) {
        this.id = id;
        this.manufacturerID = manufacturerID;
        this.name = name;
        this.motorType = motorType;
    }

}
