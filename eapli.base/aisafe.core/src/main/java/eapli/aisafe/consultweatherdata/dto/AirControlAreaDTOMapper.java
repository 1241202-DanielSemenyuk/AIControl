package eapli.aisafe.consultweatherdata.dto;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;

import java.util.ArrayList;
import java.util.List;

public class AirControlAreaDTOMapper {

    public AirControlAreaDTO toDTO(final AirControlArea area) {
        if (area == null) {
            throw new IllegalArgumentException("Air control area cannot be null");
        }

        final Long areaCode = area.identity();
        return new AirControlAreaDTO("Air Control Area " + areaCode, areaCode);
    }

    public List<AirControlAreaDTO> toDTO(final Iterable<AirControlArea> areas) {
        if (areas == null) {
            throw new IllegalArgumentException("Air control area list cannot be null");
        }

        final List<AirControlAreaDTO> result = new ArrayList<>();
        for (final AirControlArea area : areas) {
            result.add(toDTO(area));
        }
        return result;
    }
}
