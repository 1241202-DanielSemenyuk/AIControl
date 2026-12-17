package eapli.aisafe.flight.imports.dto;

public class CoordinateDTO {
    public final Double latitude;
    public final Double longitude;
    public final ValueUnitDTO altitude;

    public CoordinateDTO(Double latitude, Double longitude, ValueUnitDTO altitude) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.altitude = altitude;
    }
}
