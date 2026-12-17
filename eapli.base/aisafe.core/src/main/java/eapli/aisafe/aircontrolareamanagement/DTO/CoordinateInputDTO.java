package eapli.aisafe.aircontrolareamanagement.DTO;

/**
 * DTO for coordinate input when registering an Air Control Area.
 */
public class CoordinateInputDTO {
    public final double latitude;
    public final double longitude;
    public final double elevation;

    public CoordinateInputDTO(final double latitude, final double longitude, final double elevation) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.elevation = elevation;
    }
}
