package eapli.aisafe.registeraircraftmodel.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

@Embeddable
public class ModelType implements ValueObject {

    private final String modelType;

    public ModelType() {
        this.modelType = "";
    }

    public ModelType(String modelType) {
        if (modelType == null || modelType.trim().isEmpty()) {
            throw new IllegalArgumentException("Model type cannot be null or empty.");
        }

        if (modelType.length() > 55) {
            throw new IllegalArgumentException("Model type cannot be longer than 55 characters.");
        }

        this.modelType = modelType;
    }

}
