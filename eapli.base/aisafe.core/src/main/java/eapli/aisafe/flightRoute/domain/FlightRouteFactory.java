package eapli.aisafe.flightRoute.domain;

import eapli.aisafe.airportmanagement.domain.Airport;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.flightRoute.DTO.FlightRouteDTO;
import eapli.framework.domain.model.DomainFactory;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;

public class FlightRouteFactory implements DomainFactory<FlightRoute> {
    private final FlightRouteDTO dto;
    private final String routeCode;
    private final Map<Airport, Airport> airports;
    private final AirTransportCompany airTransportCompany;

    public FlightRouteFactory(FlightRouteDTO dto, String routeCode, Map<Airport, Airport> airports, AirTransportCompany airTransportCompany) {
        this.dto = dto;
        this.routeCode = routeCode;
        this.airports = airports;
        this.airTransportCompany = airTransportCompany;
    }

    @Override
    public FlightRoute build() {
        if (dto == null) {
            throw new IllegalArgumentException("FlightRouteDTO cannot be null");
        }

        // Route code
        final RouteCode rc = new RouteCode(this.routeCode);

        // Load type (from string to enum)
        final LoadType lt = new LoadType(LoadType.Type.valueOf(dto.loadType.trim().toUpperCase()));

        // Route type
        final RouteType rt = new RouteType(RouteType.Type.valueOf(dto.routeType.trim().toUpperCase()));

        // Activation / Deactivation dates
        final LocalDate actDate = dto.activationDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        final ActivationDate activationDate = new ActivationDate(actDate);

        final DeactivationDate deactivationDate = dto.deactivationDate == null ? null :
                new DeactivationDate(dto.deactivationDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate());

        // Airports: map contains start -> end
        if (airports == null || airports.isEmpty()) {
            throw new IllegalArgumentException("Airports map must contain start and end airports");
        }
        final Airport startAirport = airports.entrySet().iterator().next().getKey();
        final Airport endAirport = airports.entrySet().iterator().next().getValue();

        // Scheduled dates -> parse into Schedule value objects
        final List<Schedule> schedules = new ArrayList<>();
        if (dto.scheduledRouteDates != null) {
            for (final String s : dto.scheduledRouteDates) {
                if (s == null || s.trim().isEmpty()) {
                    continue;
                }
                schedules.add(Schedule.fromString(s));
            }
        }

        // Build FlightRoute
        return new FlightRoute(rc, lt, rt, activationDate, deactivationDate, startAirport, endAirport, this.airTransportCompany, schedules);
    }


}
