package eapli.aisafe.aircraft.DTO;

import eapli.aisafe.aircraft.domain.Aircraft;

import java.util.ArrayList;
import java.util.List;

/**
 * Mapper component responsible for converting {@link Aircraft} domain entities into {@link AircraftDTO}s.
 * <p>
 * This class ensures that the domain boundaries are respected by extracting primitive values
 * from the rich domain model and aggregating them into a simple, transferrable object.
 * </p>
 */
public class AircraftDTOMapper {

    /**
     * Converts a single {@link Aircraft} entity into an {@link AircraftDTO}.
     *
     * @param aircraft the domain entity to convert.
     * @return the resulting DTO.
     */
    public AircraftDTO toDTO(Aircraft aircraft) {
        return new AircraftDTO(
                aircraft.identity(),
                aircraft.cabinConfiguration().totalSeats(),
                aircraft.operationalStatus().status(),
                aircraft.model().manufacturer().name().toString(),
                aircraft.model().modelName().toString(),
                aircraft.age()
        );
    }

    /**
     * Converts a collection of {@link Aircraft} entities into a list of {@link AircraftDTO}s.
     *
     * @param aircrafts the iterable collection of domain entities to convert.
     * @return a list containing the resulting DTOs.
     */
    public List<AircraftDTO> toDTO(Iterable<Aircraft> aircrafts) {
        List<AircraftDTO> dtos = new ArrayList<>();
        aircrafts.forEach(a -> dtos.add(toDTO(a)));
        return dtos;
    }
}