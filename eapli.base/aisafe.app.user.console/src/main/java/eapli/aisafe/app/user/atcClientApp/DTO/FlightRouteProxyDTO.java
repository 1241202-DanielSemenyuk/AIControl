package eapli.aisafe.app.user.atcClientApp.DTO;

public class FlightRouteProxyDTO {

    public Long startAirportId;
    public Long endAirportId;
    public String loadType;
    public String routeType;
    public String activationDate;
    public String deactivationDate;
    public String[] scheduledDates;

    public FlightRouteProxyDTO(Long startAirportId, Long endAirportId, String loadType, String routeType, String activationDate, String deactivationDate, String[] scheduledDates) {
            this.startAirportId = startAirportId;
            this.endAirportId = endAirportId;
            this.loadType = loadType;
            this.routeType = routeType;
            this.activationDate = activationDate;
            this.deactivationDate = deactivationDate;
            this.scheduledDates = scheduledDates;
    }
}
