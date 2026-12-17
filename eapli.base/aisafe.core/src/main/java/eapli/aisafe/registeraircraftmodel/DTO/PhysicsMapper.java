package eapli.aisafe.registeraircraftmodel.DTO;

import eapli.aisafe.registeraircraftmodel.domain.ACMPhysics;

public class PhysicsMapper {

    public ACMPhysics toDomain(final PhysicsDTO dto) {
        return new ACMPhysics(dto.emptyWeight, dto.maxTakeOffWeight, dto.maxZeroFuelWeight, dto.maxFuelCapacity,
                dto.maxPassengerCapacity);
    }

    public PhysicsDTO toDTO(ACMPhysics  physics) {
        return new PhysicsDTO(physics.getEmptyWeight(), physics.getMaxTakeOffWeight(), physics.getMaxZeroFuelWeight(),
                physics.getMaxFuelCapacity(), physics.maxPassengerCapacity());
    }

}
