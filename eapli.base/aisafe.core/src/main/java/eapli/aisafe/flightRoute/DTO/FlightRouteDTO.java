package eapli.aisafe.flightRoute.DTO;

import java.util.Calendar;
import java.util.List;

public class FlightRouteDTO {


    public Long startAirportId;
    public Long endAirportId;


    public String loadType;
    public String routeType;


    public Calendar activationDate;
    public Calendar deactivationDate;


    public List<String> scheduledRouteDates;

    public FlightRouteDTO(final Long startAirportId, final Long endAirportId,
                          final String loadType, final String routeType,
                          final Calendar activationDate, final Calendar deactivationDate,
                          final List<String> scheduledRouteDates) {
        this.startAirportId = startAirportId;
        this.endAirportId = endAirportId;
        this.loadType = loadType;
        this.routeType = routeType;
        this.activationDate = activationDate;
        this.deactivationDate = deactivationDate;
        this.scheduledRouteDates = scheduledRouteDates;
    }

    protected FlightRouteDTO() {

    }
}
