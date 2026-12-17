package eapli.aisafe.registerweatherdata.DTO;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;

import java.util.ArrayList;
import java.util.List;

public class AirControlAreaDTOMapper {

    public AirControlAreaDTO toDTO(AirControlArea area) {
        return new AirControlAreaDTO(area.identity());
    }

    public List<AirControlAreaDTO> toDTO(Iterable<AirControlArea> areas) {
        List<AirControlAreaDTO> dtos = new ArrayList<>();
        for (AirControlArea area : areas) {
            dtos.add(new AirControlAreaDTO(area.identity()));
        }
        return dtos;
    }
}