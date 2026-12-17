package eapli.aisafe.registerweatherdata.DTO;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;

import java.util.ArrayList;
import java.util.List;

public class AirControlAreaDTO {

    public final Long areaCode;

    public AirControlAreaDTO(Long areaCode) {
        this.areaCode = areaCode;
    }

}
