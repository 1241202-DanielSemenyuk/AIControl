package eapli.aisafe.registeraircraftmodel.DTO;

import eapli.aisafe.registeraircraftmodel.domain.WeightCharacteristics;

public class WeightCharacteristicsMapper {

    public WeightCharacteristicsDTO toDTO(WeightCharacteristics weightCharacteristics) {
        return new WeightCharacteristicsDTO(weightCharacteristics.getDragCoefficient(), weightCharacteristics.getLiftCoefficient(), weightCharacteristics.getWingArea(), weightCharacteristics.getAspectRatio(), weightCharacteristics.getServiceCeiling(), weightCharacteristics.getCruiseSpeed(), weightCharacteristics.getMotorizationType());
    }

}
