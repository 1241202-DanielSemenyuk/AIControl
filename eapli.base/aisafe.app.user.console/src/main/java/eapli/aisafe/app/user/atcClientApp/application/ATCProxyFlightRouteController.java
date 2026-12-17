package eapli.aisafe.app.user.atcClientApp.application;

import eapli.aisafe.app.user.atcClientApp.DTO.FlightRouteProxyDTO;
import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;
import eapli.aisafe.flightRoute.DTO.FlightRouteDTO;

import java.io.IOException;
import java.util.List;

public class ATCProxyFlightRouteController {
    private final ATCClient client;

    public ATCProxyFlightRouteController(ATCClient client) {
        this.client = client;
    }

    public List<String> getAirports() {
        try {
            client.send("LIST_AIRPORTS");
            return client.receiveList("AIRPORT_LIST_START", "AIRPORT_LIST_END");
        } catch (IOException e) {
            System.err.println("Error listing airports: " + e.getMessage());
            return null;
        }
    }

    public String createFlightRoute(FlightRouteProxyDTO dto) {
        try {
            StringBuilder sb = new StringBuilder("CREATE_FLIGHT_ROUTE");
            sb.append(",").append(dto.startAirportId)
              .append(",").append(dto.endAirportId)
              .append(",").append(dto.loadType)
              .append(",").append(dto.routeType)
              .append(",").append(dto.activationDate)
              .append(",").append(dto.deactivationDate);
            
            for (String date : dto.scheduledDates) {
                sb.append(",").append(date);
            }
            
            client.send(sb.toString());
            return client.receive();
        } catch (IOException e) {
            return "ERROR: " + e.getMessage();
        }
    }
}
