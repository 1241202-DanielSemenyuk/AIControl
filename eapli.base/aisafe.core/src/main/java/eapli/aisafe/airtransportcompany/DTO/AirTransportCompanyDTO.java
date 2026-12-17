package eapli.aisafe.airtransportcompany.DTO;

public class AirTransportCompanyDTO {
    public final String companyName;
    public final String IATACode;
    public final String ICAOCode;

    public AirTransportCompanyDTO(final String companyName, final String IATACode, final String ICAOCode){
        this.companyName = companyName;
        this.IATACode = IATACode;
        this.ICAOCode = ICAOCode;
    }
}
