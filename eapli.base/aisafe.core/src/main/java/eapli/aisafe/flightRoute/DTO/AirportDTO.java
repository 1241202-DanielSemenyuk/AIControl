package eapli.aisafe.flightRoute.DTO;

public class AirportDTO {
    public Long id;
    public String IATACode;

    public AirportDTO(final Long id, final String IATACode) {
        this.id = id;
        this.IATACode = IATACode;
    }

    protected AirportDTO() {
    }
}