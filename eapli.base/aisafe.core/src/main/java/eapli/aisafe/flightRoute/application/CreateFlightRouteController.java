package eapli.aisafe.flightRoute.application;

import eapli.aisafe.airportmanagement.domain.Airport;
import eapli.aisafe.airportmanagement.repositories.AirportRepository;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.flightRoute.DTO.AirportDTO;
import eapli.aisafe.flightRoute.DTO.FlightRouteDTO;
import eapli.aisafe.flightRoute.domain.FlightRoute;
import eapli.aisafe.flightRoute.domain.FlightRouteFactory;
import eapli.aisafe.flightRoute.domain.service.FlightRouteService;
import eapli.aisafe.flightRoute.repositories.FlightRouteRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class CreateFlightRouteController {
    private final AuthorizationService authz;
    private final TransactionalContext transaction;
    private final FlightRouteRepository flightRouteRepo;
    private final AirportRepository airportRepo;
    private final ATCCollaboratorRepository atcRepo;

    public CreateFlightRouteController(final AuthorizationService authz, final RepositoryFactory repoFactory) {
        this.transaction = repoFactory.newTransactionalContext();
        this.authz = authz;
        this.flightRouteRepo = repoFactory.flightRoutes(transaction);
        this.airportRepo = repoFactory.airports();
        this.atcRepo = repoFactory.atcCollaborators();

        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
    }


    public boolean createFlightRoute(FlightRouteDTO dto) {
        transaction.beginTransaction();

        try {
            FlightRouteService service = new FlightRouteService(flightRouteRepo, atcRepo, airportRepo);
            FlightRoute newRoute = service.createFlightRoute(dto, authz.session());

            flightRouteRepo.save(newRoute);
            transaction.commit();
            return true;

        }  catch (IllegalStateException e) {
            transaction.rollback();
            return false;

        } catch (Exception e) {
            transaction.rollback();
            throw e;
        } finally {
            transaction.close();
        }
    }

    public boolean similarRoutesVerification(FlightRouteDTO dto){
        FlightRouteService service = new FlightRouteService(flightRouteRepo,atcRepo,airportRepo);
        return service.findSimilarRoutes(dto);
    }



    public List<AirportDTO> allAirports(){
        List<AirportDTO> airportDTOS = new ArrayList<>();
        Iterable<Airport> airports = airportRepo.findAll();

        for(Airport airport : airports){
            AirportDTO dto = airport.toDTO();
            airportDTOS.add(dto);
        }

        return airportDTOS;
    }
}
