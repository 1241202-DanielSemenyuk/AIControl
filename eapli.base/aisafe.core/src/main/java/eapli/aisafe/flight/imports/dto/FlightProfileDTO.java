package eapli.aisafe.flight.imports.dto;

import java.util.List;

public class FlightProfileDTO {
    public final List<ProfilePointDTO> climb;
    public final List<ProfilePointDTO> descend;
    public final ProfileSpeedDTO cruise;

    public FlightProfileDTO(List<ProfilePointDTO> climb, List<ProfilePointDTO> descend, ProfileSpeedDTO cruise) {
        this.climb = climb;
        this.descend = descend;
        this.cruise = cruise;
    }
}
