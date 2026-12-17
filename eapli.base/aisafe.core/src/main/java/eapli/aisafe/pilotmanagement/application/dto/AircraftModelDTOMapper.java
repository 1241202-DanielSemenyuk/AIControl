package eapli.aisafe.pilotmanagement.application.dto;

import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;

import java.util.ArrayList;
import java.util.List;

public class AircraftModelDTOMapper {

    public static Iterable<AircraftModelDTO> toDTO(Iterable<AircraftModel> models) {
        final List<AircraftModelDTO> dtos = new ArrayList<>();
        for (final AircraftModel m : models) {
            dtos.add(AircraftModelDTO.from(m));
        }
        return dtos;
    }
}
