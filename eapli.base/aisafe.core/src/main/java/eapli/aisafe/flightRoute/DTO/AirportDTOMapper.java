package eapli.aisafe.flightRoute.DTO;

import eapli.aisafe.airportmanagement.domain.Airport;

public class AirportDTOMapper {

    public AirportDTO toDTO(final Airport airport) {
        return new AirportDTO(airport.identity(), airport.iata().toString());
    }
}