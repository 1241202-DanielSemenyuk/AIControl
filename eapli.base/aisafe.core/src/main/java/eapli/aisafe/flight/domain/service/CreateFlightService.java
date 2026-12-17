package eapli.aisafe.flight.domain.service;

import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.aircraft.domain.AircraftRegistration;
import eapli.aisafe.aircraft.repositories.AircraftRepository;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.aisafe.flightRoute.domain.FlightRoute;
import eapli.aisafe.flightRoute.domain.RouteCode;
import eapli.aisafe.flightRoute.repositories.FlightRouteRepository;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.aisafe.pilotmanagement.repositories.PilotRepository;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.domain.repositories.TransactionalContext;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Domain Service responsible for the creation of a {@link Flight}.
 * <p>
 * This service acts as a transactional coordinator to instantiate the Flight aggregate.
 * It ensures cross-aggregate business rules are respected, such as verifying
 * that the Pilot's Air Transport Company matches both the Route's and Aircraft's company.
 * It also checks if the route is active and if the aircraft is decommissioned.
 */
public class CreateFlightService {

    private final FlightRepository flightRepo;
    private final FlightRouteRepository routeRepo;
    private final AircraftRepository aircraftRepo;
    private final PilotRepository pilotRepo;
    private final TransactionalContext transactionalContext;

    public CreateFlightService(final FlightRepository flightRepo, final FlightRouteRepository routeRepo,final AircraftRepository aircraftRepo, final PilotRepository pilotRepo,
                               final TransactionalContext tx) {
        this.flightRepo = flightRepo;
        this.routeRepo = routeRepo;
        this.aircraftRepo = aircraftRepo;
        this.pilotRepo = pilotRepo;
        this.transactionalContext = tx;
    }

    /**
     * Creates a new Flight and persists it in the repository.
     * <p>
     * Ensures all associated entities (Pilot, Route, Aircraft) exist and comply with the domain rules
     * before persisting the flight in a single transaction.
     *
     * @param flightDesignatorStr  the unique designator for the flight
     * @param routeCode            the code of the flight route
     * @param aircraftRegistration the registration of the aircraft assigned to the flight
     * @param pilotEmail           the email of the pilot responsible for the flight
     * @return the created {@link Flight} entity
     * @throws IllegalArgumentException if any of the dependencies are not found or constraints fail
     * @throws RuntimeException if the aircraft is retired or the route is deactivated
     */
    public Flight createFlight(final String flightDesignatorStr, final String routeCode, final String aircraftRegistration, final String pilotEmail) {

        Flight flight;
        this.transactionalContext.beginTransaction();
        try{
            final FlightDesignator designator = new FlightDesignator(flightDesignatorStr);

            if (flightRepo.ofIdentity(designator).isPresent()) {
                throw new IllegalArgumentException("Flight with designator " + flightDesignatorStr + " already exists.");
            }

            final Pilot pilot = pilotRepo.findByEmail(EmailAddress.valueOf(pilotEmail))
                    .orElseThrow(() -> new IllegalArgumentException("Pilot with email " + pilotEmail + " not found."));

            final FlightRoute route = routeRepo.ofRouteCode(new RouteCode(routeCode))
                    .orElseThrow(() -> new IllegalArgumentException("Flight route with code " + routeCode + " not found."));

            final AircraftRegistration registration = new AircraftRegistration(aircraftRegistration);
            final Aircraft aircraft = aircraftRepo.ofIdentity(registration).orElseThrow(() -> new IllegalArgumentException("Aircraft with registration " + aircraftRegistration + " not found."));

            validateATC(pilot, route, aircraft);

            if(aircraft.isDecomissined()){
                throw new RuntimeException("Aircraft is retired!");
            }

            if(!route.isRouteActive(LocalDate.now())){
                throw new RuntimeException("The route is deactivated");
            }

            flight = new Flight(designator, route, pilot, aircraft);
            flightRepo.save(flight);

            this.transactionalContext.commit();
        } catch (Exception e) {
            this.transactionalContext.rollback();
            throw new RuntimeException(e);
        }


        return flight;
    }

    /**
     * Validates if the Pilot, Route, and Aircraft belong to the same Air Transport Company.
     *
     * @param pilot    the pilot
     * @param route    the flight route
     * @param aircraft the aircraft
     * @throws IllegalArgumentException if the companies do not match
     */
    private void validateATC(final Pilot pilot, final FlightRoute route, final Aircraft aircraft) {
        final Long pilotCompanyId = pilot.companyId();
        final AirTransportCompany routeATC = route.airTransportCompany();
        final AirTransportCompany aircraftATC = aircraft.company();

        if (!pilotCompanyId.equals(routeATC.identity())) {
            throw new IllegalArgumentException("Pilot's Air Transport Company does not match the Route's.");
        }

        if (!pilotCompanyId.equals(aircraftATC.identity())) {
            throw new IllegalArgumentException("Pilot's Air Transport Company does not match the Aircraft's.");
        }
    }
}
