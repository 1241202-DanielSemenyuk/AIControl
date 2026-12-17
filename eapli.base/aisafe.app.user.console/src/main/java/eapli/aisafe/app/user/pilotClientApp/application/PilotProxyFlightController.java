package eapli.aisafe.app.user.pilotClientApp.application;

import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;
import eapli.aisafe.app.user.pilotClientApp.DTO.FlightDTO;
import eapli.aisafe.app.user.pilotClientApp.DTO.FlightPlanDTO;
import eapli.aisafe.app.user.pilotClientApp.DTO.RouteScheduleDTO;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

public class PilotProxyFlightController {

    private final ATCClient client;

    public PilotProxyFlightController(ATCClient client) {
        this.client = client;
    }

    public Optional<String> checkFlight(String designator) {
        try {
            client.send("CHECK_FLIGHT," + designator);
            String response = client.receive();
            if (response.startsWith("SUCCESS:EXISTS")) {
                return Optional.of(designator);
            }
            return Optional.empty();
        } catch (IOException e) {
            throw new RuntimeException("Error checking flight: " + e.getMessage());
        }
    }

    public void createFlight(String designator, String routeCode, String aircraftReg) {
        try {
            client.send("CREATE_FLIGHT," + designator + "," + routeCode + "," + aircraftReg);
            String response = client.receive();
            if (!response.startsWith("SUCCESS:")) {
                throw new RuntimeException("Failed to create flight: " + response);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error creating flight: " + e.getMessage());
        }
    }

    public List<RouteScheduleDTO> getRouteSchedules(String designator) {
        try {
            client.send("GET_ROUTE_SCHEDULES," + designator);
            String response = client.receive();
            if (response.startsWith("SUCCESS:")) {
                String payload = response.substring("SUCCESS:".length());
                List<RouteScheduleDTO> dtos = new ArrayList<>();
                if (!payload.equals("NONE") && !payload.isEmpty()) {
                    String[] items = payload.split(";");
                    for (String item : items) {
                        if (!item.trim().isEmpty()) {
                            dtos.add(RouteScheduleDTO.fromTCP(item));
                        }
                    }
                }
                return dtos;
            }
            throw new RuntimeException("Failed to get schedules: " + response);
        } catch (IOException e) {
            throw new RuntimeException("Error getting schedules: " + e.getMessage());
        }
    }

    public String[] getFlightPlanTypes() {
        try {
            client.send("GET_FLIGHT_PLAN_TYPES");
            String response = client.receive();
            if (response.startsWith("SUCCESS:")) {
                String typesStr = response.substring("SUCCESS:".length());
                return typesStr.split(",");
            }
            throw new RuntimeException("Failed to get types: " + response);
        } catch (IOException e) {
            throw new RuntimeException("Error getting types: " + e.getMessage());
        }
    }

    public void createFlightPlan(String designator, LocalDateTime dateTime, String type, String dslContent) {
        try {
            String base64Dsl = Base64.getEncoder().encodeToString(dslContent.getBytes());
            String dateStr = dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
            client.send("CREATE_FLIGHT_PLAN," + designator + "," + dateStr + "," + type + "," + base64Dsl);
            String response = client.receive();
            if (!response.startsWith("SUCCESS:")) {
                throw new RuntimeException("Failed to create flight plan: " + response);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error creating flight plan: " + e.getMessage());
        }
    }

    public void createFlightPlanFromFile(String aircraftReg, String type, String dslContent) {
        try {
            String base64Dsl = Base64.getEncoder().encodeToString(dslContent.getBytes());
            client.send("CREATE_FLIGHT_PLAN_FROM_FILE," + aircraftReg + "," + type + "," + base64Dsl);
            String response = client.receive();
            if (!response.startsWith("SUCCESS:")) {
                throw new RuntimeException("Failed to create flight plan from file: " + response);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error creating flight plan from file: " + e.getMessage());
        }
    }

    public List<FlightDTO> getPendingFlights() {
        try {
            client.send("GET_PENDING_FLIGHTS");
            String response = client.receive();
            if (response.startsWith("SUCCESS:")) {
                String payload = response.substring("SUCCESS:".length());
                List<FlightDTO> dtos = new ArrayList<>();
                if (!payload.equals("NONE") && !payload.isEmpty()) {
                    String[] items = payload.split(";");
                    for (String item : items) {
                        if (!item.trim().isEmpty()) {
                            dtos.add(FlightDTO.fromTCP(item));
                        }
                    }
                }
                return dtos;
            }
            throw new RuntimeException("Failed to get pending flights: " + response);
        } catch (IOException e) {
            throw new RuntimeException("Error getting pending flights: " + e.getMessage());
        }
    }

    public List<FlightPlanDTO> getDraftFlightPlans(String flightId) {
        try {
            client.send("GET_DRAFT_FLIGHT_PLANS," + flightId);
            String response = client.receive();
            if (response.startsWith("SUCCESS:")) {
                String payload = response.substring("SUCCESS:".length());
                List<FlightPlanDTO> dtos = new ArrayList<>();
                if (!payload.equals("NONE") && !payload.isEmpty()) {
                    String[] items = payload.split(";");
                    for (String item : items) {
                        if (!item.trim().isEmpty()) {
                            dtos.add(FlightPlanDTO.fromTCP(item));
                        }
                    }
                }
                return dtos;
            }
            throw new RuntimeException("Failed to get draft flight plans: " + response);
        } catch (IOException e) {
            throw new RuntimeException("Error getting draft plans: " + e.getMessage());
        }
    }

    public String testFlightPlan(String flightId, String planId) {
        try {
            client.send("TEST_FLIGHT_PLAN," + flightId + "," + planId);
            String response = client.receive();
            if (response.startsWith("SUCCESS:")) {
                return response.substring("SUCCESS:".length());
            }
            throw new RuntimeException("Failed to test flight plan: " + response);
        } catch (IOException e) {
            throw new RuntimeException("Error testing flight plan: " + e.getMessage());
        }
    }
}
