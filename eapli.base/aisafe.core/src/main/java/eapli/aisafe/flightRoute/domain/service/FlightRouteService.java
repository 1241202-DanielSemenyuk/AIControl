package eapli.aisafe.flightRoute.domain.service;

import eapli.aisafe.airportmanagement.domain.Airport;
import eapli.aisafe.airportmanagement.repositories.AirportRepository;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.flightRoute.DTO.FlightRouteDTO;
import eapli.aisafe.flightRoute.domain.FlightRoute;
import eapli.aisafe.flightRoute.domain.FlightRouteFactory;
import eapli.aisafe.flightRoute.repositories.FlightRouteRepository;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class FlightRouteService {

    private final FlightRouteRepository routeRepo;
    private final ATCCollaboratorRepository atcRepo;
    private final AirportRepository airportRepo;

    public FlightRouteService(FlightRouteRepository routeRepo, ATCCollaboratorRepository atcRepo, AirportRepository airportRepo) {
        this.routeRepo = routeRepo;
        this.atcRepo = atcRepo;
        this.airportRepo = airportRepo;
    }

    public boolean findSimilarRoutes(FlightRouteDTO dto){
        return routeRepo.findSimilarRoutes(dto);
    }

    public boolean findDuplicate(FlightRouteDTO dto){
        return routeRepo.findDuplicate(dto);
    }

    public AirTransportCompany getATC(Optional<UserSession> session){
        if (session == null || session.isEmpty()) {
            throw new IllegalArgumentException("User session is required to generate route code");
        }

        final SystemUser user = session.get().authenticatedUser();
        final EmailAddress email = user.email();

        // find the collaborator by the user's email (UserProfile identity is the email)
        final Optional<ATCCollaborator> collaboratorOpt = atcRepo.findByEmail(email.toString());
        final ATCCollaborator collaborator = collaboratorOpt.orElseThrow(() ->
                new IllegalStateException("ATC collaborator not found for email: " + email));

        final AirTransportCompany company = collaborator.airTransportCompany();
        if (company == null) {
            throw new IllegalStateException("ATC collaborator has no associated air transport company");
        }

        return company;
    }

    public String generateRouteCode(Optional<UserSession> session){

        AirTransportCompany company = getATC(session);
        final String iata = company.iataCode().code();


        final long existing = routeRepo.countByAirTransportCompanyId(company.identity());
        final long next = existing + 1;

        return iata + next;
    }

    public FlightRoute createFlightRoute(FlightRouteDTO dto, Optional<UserSession> session) {
        if (findDuplicate(dto)) {
            throw new IllegalStateException("A duplicate flight route already exists.");
        }

        ATCCollaborator atc = getATCCollaborator(session);
        String routeCode = generateRouteCode(session);
        Map<Airport, Airport> airports = getAirports(dto);

        FlightRouteFactory factory = new FlightRouteFactory(dto, routeCode, airports, atc.airTransportCompany());
        return factory.build();
    }

    public ATCCollaborator getATCCollaborator(Optional<UserSession> session) {
        if (session == null || session.isEmpty()) {
            throw new IllegalArgumentException("User session is required.");
        }

        final SystemUser user = session.get().authenticatedUser();
        final EmailAddress email = user.email();

        return atcRepo.findByEmail(email.toString())
                .orElseThrow(() -> new IllegalStateException(
                        "ATC collaborator not found for email: " + email));
    }

    public Map<Airport, Airport> getAirports(FlightRouteDTO dto){
        Map<Airport,Airport> airports = new HashMap<>();

        Airport start = airportRepo.ofIdentity(dto.startAirportId).get();
        Airport end = airportRepo.ofIdentity(dto.endAirportId).get();
        airports.put(start,end);
        return airports;
    }


}
