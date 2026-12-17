package eapli.aisafe.flight.imports.dto;

import java.util.List;

public class FlightPlanDTO {
    public final String flightDesignator;
    public final String type;
    public final RouteDTO route;
    public final List<LegDTO> legs;

    public FlightPlanDTO(String flightDesignator, String type, RouteDTO route, List<LegDTO> legs) {
        this.flightDesignator = flightDesignator;
        this.type = type;
        this.route = route;
        this.legs = legs;
    }
}
