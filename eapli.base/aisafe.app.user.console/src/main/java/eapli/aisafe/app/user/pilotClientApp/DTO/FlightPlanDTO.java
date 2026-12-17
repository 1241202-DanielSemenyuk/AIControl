package eapli.aisafe.app.user.pilotClientApp.DTO;

public class FlightPlanDTO {
    public final String id;
    public final String state;
    public final String departureTime;

    public FlightPlanDTO(final String id, final String state, final String departureTime) {
        this.id = id;
        this.state = state;
        this.departureTime = departureTime;
    }

    public static FlightPlanDTO fromTCP(final String tcpLine) {
        String[] parts = tcpLine.split("\\|");
        if (parts.length >= 3) {
            return new FlightPlanDTO(parts[0], parts[1], parts[2]);
        }
        return new FlightPlanDTO("UNKNOWN", "UNKNOWN", "UNKNOWN");
    }
}
