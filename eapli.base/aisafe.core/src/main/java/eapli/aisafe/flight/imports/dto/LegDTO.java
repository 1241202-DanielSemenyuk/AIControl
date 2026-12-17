package eapli.aisafe.flight.imports.dto;

import java.util.List;

public class LegDTO {
    public final AirportTimeDTO departure;
    public final AirportTimeDTO arrival;
    public final ValueUnitDTO fuel;
    public final FlightProfileDTO flightProfile;
    public final List<SegmentDTO> segments;

    public LegDTO(AirportTimeDTO departure, AirportTimeDTO arrival, ValueUnitDTO fuel, FlightProfileDTO flightProfile, List<SegmentDTO> segments) {
        this.departure = departure;
        this.arrival = arrival;
        this.fuel = fuel;
        this.flightProfile = flightProfile;
        this.segments = segments;
    }
}
