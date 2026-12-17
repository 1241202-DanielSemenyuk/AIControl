package eapli.aisafe.registeraircraftmodel.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

@Embeddable
public class ACMPhysics implements ValueObject {

    private final double emptyWeight;
    private final double maxTakeOffWeight;
    private final double maxZeroFuelWeight;
    private final double maxFuelCapacity;
    private final int maxPassengerCapacity;

    public ACMPhysics() {
        this.emptyWeight = 0;
        this.maxTakeOffWeight = 0;
        this.maxZeroFuelWeight = 0;
        this.maxFuelCapacity = 0;
        this.maxPassengerCapacity = 0;
    }

    public ACMPhysics(double emptyWeight, double maxTakeOffWeight, double maxZeroFuelWeight, double maxFuelCapacity,
                      int maxPassengerCapacity) {
        validateNonNegativeAndFinite(emptyWeight, "emptyWeight");
        validateNonNegativeAndFinite(maxTakeOffWeight, "maxTakeOffWeight");
        validateNonNegativeAndFinite(maxZeroFuelWeight, "maxZeroFuelWeight");
        validateNonNegativeAndFinite(maxFuelCapacity, "maxFuelCapacity");
        if (maxPassengerCapacity < 0) {
            throw new IllegalArgumentException("maxPassengerCapacity must be a non-negative value");
        }

        this.emptyWeight = emptyWeight;
        this.maxTakeOffWeight = maxTakeOffWeight;
        this.maxZeroFuelWeight = maxZeroFuelWeight;
        this.maxFuelCapacity = maxFuelCapacity;
        this.maxPassengerCapacity = maxPassengerCapacity;
    }

    private static void validateNonNegativeAndFinite(double value, String fieldName) {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException(fieldName + " must be a finite non-negative value");
        }
    }

    public double getEmptyWeight() {
        return emptyWeight;
    }

    public double getMaxTakeOffWeight() {
        return maxTakeOffWeight;
    }

    public double getMaxZeroFuelWeight() {
        return maxZeroFuelWeight;
    }

    public double getMaxFuelCapacity() {
        return maxFuelCapacity;
    }

    public int maxPassengerCapacity() {
        return maxPassengerCapacity;
    }
}
