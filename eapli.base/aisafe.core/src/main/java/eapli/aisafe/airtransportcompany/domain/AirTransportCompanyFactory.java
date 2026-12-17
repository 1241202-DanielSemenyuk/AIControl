package eapli.aisafe.airtransportcompany.domain;

import eapli.aisafe.airtransportcompany.DTO.AirTransportCompanyDTO;
import eapli.framework.domain.model.DomainFactory;

public class AirTransportCompanyFactory implements DomainFactory<AirTransportCompany> {
    @Override
    public AirTransportCompany build() {
        throw new UnsupportedOperationException("Utilize buildAirTransportCompany");
    }

    public CompanyName buildCompanyName(AirTransportCompanyDTO dto){
        if(dto == null) {
            throw new IllegalArgumentException("Error getting information to create Company Name.");
        }

        return new CompanyName(dto.companyName);
    }

    public IATACompanyCode buildIATACompanyCode(AirTransportCompanyDTO dto){
        if(dto == null) {
            throw new IllegalArgumentException("Error getting information to create IATA Company Code.");
        }

        return new IATACompanyCode(dto.IATACode);
    }

    public ICAOCompanyCode buildICAOCompanyCode(AirTransportCompanyDTO dto){
        if(dto == null) {
            throw new IllegalArgumentException("Error getting information to create ICAO Company Code.");
        }

        return new ICAOCompanyCode(dto.ICAOCode);
    }

    public AirTransportCompany buildAirTransportCompany(CompanyName name,IATACompanyCode iata,ICAOCompanyCode icao){
        return new AirTransportCompany(name,iata,icao);
    }
}
