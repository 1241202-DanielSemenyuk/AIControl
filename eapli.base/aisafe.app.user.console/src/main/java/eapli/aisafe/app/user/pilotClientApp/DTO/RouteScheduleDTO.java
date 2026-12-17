package eapli.aisafe.app.user.pilotClientApp.DTO;

public class RouteScheduleDTO {
    public final String description;

    public RouteScheduleDTO(final String description) {
        this.description = description;
    }

    public static RouteScheduleDTO fromTCP(final String tcpLine) {
        return new RouteScheduleDTO(tcpLine.replace("|", ""));
    }
}
