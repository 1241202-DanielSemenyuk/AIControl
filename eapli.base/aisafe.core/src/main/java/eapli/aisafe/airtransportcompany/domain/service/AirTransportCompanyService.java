package eapli.aisafe.airtransportcompany.domain.service;

import eapli.aisafe.airtransportcompany.domain.*;
import eapli.aisafe.airtransportcompany.repositories.AirTransportCompanyRepository;

public class AirTransportCompanyService {

    private final AirTransportCompanyRepository atcRepo;

    public AirTransportCompanyService(AirTransportCompanyRepository atcRepo) {this.atcRepo = atcRepo;}

    public boolean verifyVOsUniqueness(CompanyName name, IATACompanyCode iataCode, ICAOCompanyCode icaoCode){
       return atcRepo.verifyVOsUniqueness(name,iataCode,icaoCode);
    }
}
