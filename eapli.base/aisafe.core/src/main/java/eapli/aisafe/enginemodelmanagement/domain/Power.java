package eapli.aisafe.enginemodelmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;

/**
 * Value Object representing the power of an engine.
 */
@Embeddable
@EqualsAndHashCode
public class Power implements ValueObject {
    private final double value;

    protected Power() {
        this.value = 0;
    }

    /**
     * Constructs a new Power value object.
     *
     * @param value the power value.
     * @throws IllegalArgumentException if the value is not strictly positive.
     */
    public Power(final double value) {
        if (value <= 0) {
            throw new IllegalArgumentException("Power must be strictly positive.");
        }
        this.value = value;
    }

    /**
     * Returns the string representation of the power.
     *
     * @return the value as a string.
     */
    @Override
    public String toString() {
        return String.valueOf(this.value);
    }
}
