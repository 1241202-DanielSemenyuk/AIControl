package eapli.aisafe.flight.imports.dto;

public class AirportTimeDTO {
    public final String airport;
    public final String date;
    public final String timeZone;
    public final String timezoneOffset;

    public AirportTimeDTO(String airport, String date, String timeZone, String timezoneOffset) {
        this.airport = airport;
        this.date = date;
        this.timeZone = timeZone;
        this.timezoneOffset = timezoneOffset;
    }
}
