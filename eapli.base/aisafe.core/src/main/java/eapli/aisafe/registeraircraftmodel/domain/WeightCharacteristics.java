package eapli.aisafe.registeraircraftmodel.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

@Embeddable
public class WeightCharacteristics implements ValueObject {

    private final double dragCoefficient;
    private final double liftCoefficient;
    private final double wingArea;
    private final double aspectRatio;
    private final double serviceCeiling;
    private final double cruiseSpeed;
    private final String motorizationType;

    public WeightCharacteristics() {
        this.dragCoefficient = 0.0;
        this.liftCoefficient = 0.0;
        this.wingArea = 0.0;
        this.aspectRatio = 0.0;
        this.serviceCeiling = 0.0;
        this.cruiseSpeed = 0.0;
        this.motorizationType = "";
    }

    public WeightCharacteristics(double dragCoefficient, double liftCoefficient, double wingArea, double aspectRatio, double serviceCeiling, double cruiseSpeed, String motorizationType) {
        validatePositiveFinite("dragCoefficient", dragCoefficient);
        validatePositiveFinite("liftCoefficient", liftCoefficient);
        validatePositiveFinite("wingArea", wingArea);
        validatePositiveFinite("aspectRatio", aspectRatio);
        validatePositiveFinite("serviceCeiling", serviceCeiling);
        validatePositiveFinite("cruiseSpeed", cruiseSpeed);
        validateRequiredText("motorizationType", motorizationType);

        this.dragCoefficient = dragCoefficient;
        this.liftCoefficient = liftCoefficient;
        this.wingArea = wingArea;
        this.aspectRatio = aspectRatio;
        this.serviceCeiling = serviceCeiling;
        this.cruiseSpeed = cruiseSpeed;
        this.motorizationType = motorizationType.trim();
    }

    private void validatePositiveFinite(final String fieldName, final double value) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be a finite value greater than 0");
        }
    }

    private void validateRequiredText(final String fieldName, final String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
    }

    public double getDragCoefficient() {
        return dragCoefficient;
    }

    public double getLiftCoefficient() {
        return liftCoefficient;
    }

    public double getWingArea() {
        return wingArea;
    }

    public double getAspectRatio() {
        return aspectRatio;
    }

    public double getServiceCeiling() {
        return serviceCeiling;
    }

    public double getCruiseSpeed() {
        return cruiseSpeed;
    }

    public String getMotorizationType() {
        return motorizationType;
    }
}
