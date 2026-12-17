package eapli.aisafe.aircraft.domain.service;

import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.flight.repositories.FlightRepository;

public class DecommissionAircraftService {

    private final FlightRepository flightRepo;


    public DecommissionAircraftService(FlightRepository flightRepo){this.flightRepo = flightRepo;}


    public boolean verifyNoPendingFlights(Aircraft aircraft){
        return flightRepo.findNoPendingFlightsByAircraft(aircraft);
    }
}
