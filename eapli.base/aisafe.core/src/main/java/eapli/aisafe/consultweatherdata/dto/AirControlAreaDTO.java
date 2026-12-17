package eapli.aisafe.consultweatherdata.dto;

public class AirControlAreaDTO {

    public final String name;
    public final Long areaCode;

    public AirControlAreaDTO(final String name, final Long areaCode) {
        this.name = name;
        this.areaCode = areaCode;
    }

    @Override
    public String toString() {
        return "AirControlAreaDTO{"
                + "name='" + name + '\''
                + ", areaCode=" + areaCode
                + '}';
    }
}
