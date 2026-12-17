package eapli.aisafe.aircontrolareamanagement.domain.services;
import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.airportmanagement.domain.Coordinates;

import java.util.List;

/**
 * Service for Air Control Area domain logic.
 */
public class AirControlAreaService {

    private final AirControlAreaRepository acaRepo;

    public AirControlAreaService(AirControlAreaRepository acaRepo) {
        this.acaRepo = acaRepo;
    }


    /**
     * Validates and coordinates the area.
     *
     * @param boundaries ValueObject that contains coordinate data.
     */
    public boolean findOverlappingCoordinates(Boundaries boundaries) {
        return acaRepo.findOverlappingCoordinates(boundaries);
    }
}
