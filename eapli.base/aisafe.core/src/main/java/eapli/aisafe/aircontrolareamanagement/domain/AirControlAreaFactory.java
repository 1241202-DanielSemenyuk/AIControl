package eapli.aisafe.aircontrolareamanagement.domain;

import eapli.aisafe.aircontrolareamanagement.DTO.CoordinateInputDTO;
import eapli.aisafe.airportmanagement.domain.Coordinates;
import eapli.framework.domain.model.DomainFactory;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Factory to create an AirControlArea, guaranteeing the integrity of internal Value Objects.
 */
public class AirControlAreaFactory implements DomainFactory<AirControlArea> {

    /**
     * Creates the AirControlArea and the related VO´s.
     *
     * @param boundaries  represents 4 coordinates containing raw data (lat, lon, alt).
     * @return A new instance of AirControlArea.
     */

    public AirControlArea createAirControlArea(Boundaries boundaries) {
        return new AirControlArea(boundaries);
    }

    public Boundaries buildBoundaries(List<CoordinateInputDTO> coordInputs){
        if (coordInputs == null) {
            throw new IllegalArgumentException("Coordinate input list cannot be null.");
        }

        List<Coordinates> coordinatesList = coordInputs.stream()
              .map(entry -> new Coordinates(entry.latitude, entry.longitude, entry.elevation))
              .collect(Collectors.toList());

        return new Boundaries(coordinatesList);
    }

    @Override
    public AirControlArea build() {
        throw new UnsupportedOperationException("Utilize createAirControlArea(coordInputs)");
    }
}