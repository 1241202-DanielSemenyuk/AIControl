package eapli.aisafe.flight.imports.dto;

public class RouteDTO {
    public final String routeCode;
    public final AirportTimeDTO departure;
    public final AirportTimeDTO arrival;

    public RouteDTO(String routeCode, AirportTimeDTO departure, AirportTimeDTO arrival) {
        this.routeCode = routeCode;
        this.departure = departure;
        this.arrival = arrival;
    }
}
