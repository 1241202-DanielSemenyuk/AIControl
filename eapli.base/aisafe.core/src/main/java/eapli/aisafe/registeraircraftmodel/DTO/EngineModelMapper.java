package eapli.aisafe.registeraircraftmodel.DTO;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.registerweatherdata.DTO.AirControlAreaDTO;

import java.util.ArrayList;
import java.util.List;

public class EngineModelMapper {

    public EngineModelDTO toDTO(EngineModel engineModel) {
        return new EngineModelDTO(engineModel.identity(), engineModel.manufacturer().identity(), engineModel.name().toString(), engineModel.motorization().toString());
    }

    public List<EngineModelDTO> toDTO(Iterable<EngineModel> engineModels) {
        List<EngineModelDTO> dtos = new ArrayList<>();
        for (EngineModel model : engineModels) {
            dtos.add(toDTO(model));
        }
        return dtos;
    }

}
