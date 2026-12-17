package eapli.aisafe.registeraircraftmodel.DTO;

import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;

import java.util.ArrayList;
import java.util.List;

public class AircraftModelMapper {

    public AircraftModelDTO toDTO(AircraftModel model) {
        return new AircraftModelDTO(model.modelName().toString(), model.manufacturer().name().toString());
    }

    public List<AircraftModelDTO> toDTO(Iterable<AircraftModel> models) {
        List<AircraftModelDTO> dtos = new ArrayList<>();
        for (AircraftModel model : models) {
            dtos.add(toDTO(model));
        }
        return dtos;
    }
}
