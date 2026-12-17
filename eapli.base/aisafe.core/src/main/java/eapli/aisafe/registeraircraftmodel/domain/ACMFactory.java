package eapli.aisafe.registeraircraftmodel.domain;

import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.registeraircraftmodel.DTO.PhysicsDTO;
import eapli.aisafe.registeraircraftmodel.DTO.WeightCharacteristicsDTO;
import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import eapli.framework.domain.model.DomainFactory;

import java.util.List;

public class ACMFactory implements DomainFactory<AircraftModel> {

    private final String modelName;
    private final Manufacturer manufacturer;
    private final String modelType;
    private final int numEngines;
    private final PhysicsDTO physics;
    private final WeightCharacteristicsDTO weightCharacteristics;
    private final List<EngineModel> engineModelList;

    public ACMFactory(final String modelName, final Manufacturer manufacturer, final String modelType, final int numEngines,
                      final PhysicsDTO physics, final WeightCharacteristicsDTO weightCharacteristics,
                      final List<EngineModel> engineModelList) {
        this.modelName = modelName;
        this.manufacturer = manufacturer;
        this.modelType = modelType;
        this.numEngines = numEngines;
        this.physics = physics;
        this.weightCharacteristics = weightCharacteristics;
        this.engineModelList = engineModelList;
    }

    @Override
    public AircraftModel build() {

        ACMPhysics acmPhysics = new ACMPhysics(physics.emptyWeight, physics.maxTakeOffWeight, physics.maxZeroFuelWeight,
                physics.maxFuelCapacity, physics.maxPassengerCapacity);
        WeightCharacteristics weightChar = new WeightCharacteristics(weightCharacteristics.dragCoefficient, weightCharacteristics.liftCoefficient, weightCharacteristics.wingArea, weightCharacteristics.aspectRatio, weightCharacteristics.serviceCeiling, weightCharacteristics.cruiseSpeed, weightCharacteristics.motorizationType);
        ModelType mType = new ModelType(modelType);
        ModelName mName = new ModelName(modelName);

        return new AircraftModel(mName, manufacturer, mType, numEngines, acmPhysics, weightChar, engineModelList);
    }

}
