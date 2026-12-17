package eapli.aisafe.app.user.pilotClientApp.DTO;

public class FlightDTO {
    public final String designator;

    public FlightDTO(final String designator) {
        this.designator = designator;
    }

    public static FlightDTO fromTCP(final String tcpLine) {
        // TCP line is just the designator directly
        return new FlightDTO(tcpLine.replace("|", ""));
    }

    @Override
    public String toString() {
        return designator;
    }
}
