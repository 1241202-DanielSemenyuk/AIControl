package eapli.aisafe.airtransportcompany.application;

import eapli.aisafe.airtransportcompany.DTO.AirTransportCompanyDTO;
import eapli.aisafe.airtransportcompany.domain.*;
import eapli.aisafe.airtransportcompany.domain.service.AirTransportCompanyService;
import eapli.aisafe.airtransportcompany.repositories.AirTransportCompanyRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

public class AirTransportCompanyController {
    private final AuthorizationService authz;
    private final AirTransportCompanyFactory factory;
    private final AirTransportCompanyRepository atcRepo;
    private final TransactionalContext transaction;

    public AirTransportCompanyController(final AuthorizationService authz, final RepositoryFactory repoFactory) {
        this.transaction = repoFactory.newTransactionalContext();
        this.atcRepo = repoFactory.airTransportCompanies(transaction);
        this.authz = authz;
        this.factory = new AirTransportCompanyFactory();
    }


    public boolean registerAirTransportCompany(final AirTransportCompanyDTO dto){
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.BACKOFFICE_OPERATOR);

        transaction.beginTransaction();

        try {
            CompanyName name = factory.buildCompanyName(dto);
            IATACompanyCode iataCode = factory.buildIATACompanyCode(dto);
            ICAOCompanyCode icaoCode = factory.buildICAOCompanyCode(dto);
            AirTransportCompanyService service = new AirTransportCompanyService(atcRepo);

            if (service.verifyVOsUniqueness(name, iataCode, icaoCode)) {
                atcRepo.save(factory.buildAirTransportCompany(name, iataCode, icaoCode));

                transaction.commit();
                return true;
            } else {
                transaction.rollback();
                return false;
            }
        } catch(Exception e) {
            transaction.rollback();
            throw e;
        } finally {
            transaction.close();
        }
    }

    /**
     * Returns all persisted Air Transport Companies so the UI can let the user choose one.
     */
    @SuppressWarnings("unused")
    public Iterable<AirTransportCompany> availableAirTransportCompanies() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.BACKOFFICE_OPERATOR);
        return atcRepo.findAll();
    }

    public AirTransportCompany registerAirTransportCompanyForCollaborator(final AirTransportCompanyDTO dto){
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.BACKOFFICE_OPERATOR);

        transaction.beginTransaction();

        try {
            CompanyName name = factory.buildCompanyName(dto);
            IATACompanyCode iataCode = factory.buildIATACompanyCode(dto);
            ICAOCompanyCode icaoCode = factory.buildICAOCompanyCode(dto);
            AirTransportCompanyService service = new AirTransportCompanyService(atcRepo);

            if (service.verifyVOsUniqueness(name, iataCode, icaoCode)) {

                final AirTransportCompany atc = factory.buildAirTransportCompany(name, iataCode, icaoCode);
                final AirTransportCompany savedAtc = atcRepo.save(atc);

                transaction.commit();
                return savedAtc;

            } else {
                transaction.rollback();
                throw new IllegalArgumentException("The company could not be registered. It might already exist (Duplicate Name, IATA, or ICAO code).");
            }
        } catch(Exception e) {
            transaction.rollback();
            throw e;
        } finally {
            transaction.close();
        }
    }

}
