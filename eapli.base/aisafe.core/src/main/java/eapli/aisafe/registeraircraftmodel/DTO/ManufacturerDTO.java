package eapli.aisafe.registeraircraftmodel.DTO;

public class ManufacturerDTO {

    public final Long id;
    public final String name;
    public final String countryID;

    public ManufacturerDTO(Long id, String name, String countryID) {
        this.id = id;
        this.name = name;
        this.countryID = countryID;
    }
}
