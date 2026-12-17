package eapli.aisafe.flight.imports.dto;

public class ProfilePointDTO {
    public final ValueUnitDTO altitude;
    public final Double width;
    public final ValueUnitDTO speed;
    public final ValueUnitDTO rate;

    public ProfilePointDTO(ValueUnitDTO altitude, Double width, ValueUnitDTO speed, ValueUnitDTO rate) {
        this.altitude = altitude;
        this.width = width;
        this.speed = speed;
        this.rate = rate;
    }
}
