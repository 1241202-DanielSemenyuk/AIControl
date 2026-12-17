package eapli.aisafe.app.user.weatherpersonClientApp.DTO;

public class AirControlAreaDTO {

    public final Long areaCode;
    public final String name;

    public AirControlAreaDTO(final Long areaCode, final String name) {
        this.areaCode = areaCode;
        this.name = name;
    }

    public static AirControlAreaDTO fromTCP(final String line) {
        if (line == null) {
            throw new IllegalArgumentException("Air control area response line cannot be null.");
        }

        final String[] fields = line.split(",", 2);
        if (fields.length != 2 || fields[1].trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid air control area response: " + line);
        }

        try {
            return new AirControlAreaDTO(
                    Long.parseLong(fields[0].trim()),
                    fields[1].trim());
        } catch (final NumberFormatException e) {
            throw new IllegalArgumentException("Invalid air control area response: " + line, e);
        }
    }
}
