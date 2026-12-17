package eapli.aisafe.aircraft.application;

import eapli.aisafe.aircraft.DTO.AircraftDTO;
import eapli.aisafe.aircraft.DTO.AircraftDTOMapper;
import eapli.aisafe.aircraft.domain.Aircraft;
// ...existing code...
import eapli.aisafe.aircraft.domain.service.DecommissionAircraftService;
import eapli.aisafe.aircraft.repositories.AircraftRepository;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.util.Optional;

public class DecommissionAircraftController {
    private final AuthorizationService authz;
    private final AircraftRepository aircraftRepo;
    private final FlightRepository flightRepo;
    private final TransactionalContext transaction;
    private final ATCCollaboratorRepository atcRepo;

    public DecommissionAircraftController(final AuthorizationService authz, final RepositoryFactory repoFactory) {
        this.transaction = repoFactory.newTransactionalContext();
        this.aircraftRepo = repoFactory.aircrafts(transaction);
        this.authz = authz;
        this.flightRepo = repoFactory.flights(transaction);
        this.atcRepo = repoFactory.atcCollaborators();
    }

    public Iterable<AircraftDTO> getAircraftsPerCompany() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        Optional<AirTransportCompany> companyOptional = getLoggedUserCompany();
        AirTransportCompany company = companyOptional.get();
        AircraftDTOMapper mapper = new AircraftDTOMapper();
        return mapper.toDTO(aircraftRepo.getAircraftsPerCompany(company));
    }

    private Optional<AirTransportCompany> getLoggedUserCompany() {
        return authz.session().flatMap(s -> {
            final String email = s.authenticatedUser().email().toString();
            return atcRepo.findByEmail(email).map(ATCCollaborator::airTransportCompany);
        });
    }

    public boolean decommissionAircraft(final AircraftDTO aircraftDTO){
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        transaction.beginTransaction();

        try{

            DecommissionAircraftService service = new DecommissionAircraftService(flightRepo);
            Optional<Aircraft> aircraftOptional = aircraftRepo.ofIdentity(aircraftDTO.aircraftRegistration);
            Aircraft aircraft = aircraftOptional.get();
            if(service.verifyNoPendingFlights(aircraft)){

                aircraft.decommission();
                aircraftRepo.save(aircraft);

                transaction.commit();
                return true;
            } else {
                transaction.rollback();
                return false;
            }
        } catch (Exception e) {
            transaction.rollback();
            throw e;
        } finally {
            transaction.close();
        }

    }

}
