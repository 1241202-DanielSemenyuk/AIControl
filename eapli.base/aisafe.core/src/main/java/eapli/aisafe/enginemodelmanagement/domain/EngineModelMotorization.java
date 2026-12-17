package eapli.aisafe.enginemodelmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.EqualsAndHashCode;

/**
 * Value Object representing the motorization type of an engine model.
 */
@Embeddable
@EqualsAndHashCode
public class EngineModelMotorization implements ValueObject {
    @Enumerated(EnumType.STRING)
    private final EngineMotorizationType type;

    protected EngineModelMotorization() {
        this.type = null;
    }

    /**
     * Constructs a new EngineModelMotorization value object.
     *
     * @param type the motorization type.
     * @throws IllegalArgumentException if the type is null.
     */
    public EngineModelMotorization(final EngineMotorizationType type) {
        if (type == null) {
            throw new IllegalArgumentException("Engine motorization type cannot be null.");
        }
        this.type = type;
    }

    /**
     * Returns the display name of the motorization type.
     *
     * @return the display name.
     */
    @Override
    public String toString() {
        return this.type.displayName();
    }
}
