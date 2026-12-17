package eapli.aisafe.app.user.atcClientApp.DTO;

public class AircraftProxyDTO {

    public String registration;
    public int firstClassSeats;
    public int businessClassSeats;
    public int economyClassSeats;
    public String manufacturingDate;
    public String modelName;
    public String manufacturerName;
    public String engineName;
    public String engineManufacturerName;
    public String countryName;

    public AircraftProxyDTO(String registration, int firstClassSeats, int businessClassSeats, int economyClassSeats, String manufacturingDate, String modelName, String manufacturerName, String engineName, String engineManufacturerName, String countryName) {
        this.registration = registration;
        this.firstClassSeats = firstClassSeats;
        this.businessClassSeats = businessClassSeats;
        this.economyClassSeats = economyClassSeats;
        this.manufacturingDate = manufacturingDate;
        this.modelName = modelName;
        this.manufacturerName = manufacturerName;
        this.engineName = engineName;
        this.engineManufacturerName = engineManufacturerName;
        this.countryName = countryName;
    }
}
