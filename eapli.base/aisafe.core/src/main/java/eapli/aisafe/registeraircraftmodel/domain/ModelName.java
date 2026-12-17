package eapli.aisafe.registeraircraftmodel.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

@Embeddable
public class ModelName implements ValueObject {

    private final String modelName;

    public ModelName() {
        this.modelName = "";
    }

    public ModelName(String modelName) {
        if (modelName == null || modelName.trim().isEmpty()) {
            throw new IllegalArgumentException("Model name cannot be null or empty.");
        }

        if (modelName.length() > 75) {
            throw new IllegalArgumentException("Model name cannot exceed 75 characters.");
        }

        this.modelName = modelName;
    }

    public String value() {
        return modelName;
    }

    @Override
    public String toString() {
        return this.modelName;
    }

}
