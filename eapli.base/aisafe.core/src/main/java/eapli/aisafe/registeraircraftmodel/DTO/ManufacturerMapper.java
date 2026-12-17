package eapli.aisafe.registeraircraftmodel.DTO;

import eapli.aisafe.manufacturermanagement.domain.Manufacturer;

import java.util.ArrayList;
import java.util.List;

public class ManufacturerMapper {

    public ManufacturerDTO toDTO(Manufacturer manufacturer) {
        return new ManufacturerDTO(manufacturer.identity(), manufacturer.name().toString(), manufacturer.country().identity().toString());
    }

    public List<ManufacturerDTO> toDTO(Iterable<Manufacturer> manufacturers) {
        List<ManufacturerDTO> dtos = new ArrayList<>();
        for (Manufacturer manufacturer : manufacturers) {
            dtos.add(toDTO(manufacturer));
        }
        return dtos;
    }

}
