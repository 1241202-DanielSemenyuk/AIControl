package eapli.aisafe.enginemodelmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;

/**
 * Value Object representing the efficiency of an engine.
 */
@Embeddable
@EqualsAndHashCode
public class Efficiency implements ValueObject {
    private final double value;

    protected Efficiency() {
        this.value = 0;
    }

    /**
     * Constructs a new Efficiency value object.
     *
     * @param value the efficiency value.
     * @throws IllegalArgumentException if the value is not strictly positive.
     */
    public Efficiency(final double value) {
        if (value <= 0) {
            throw new IllegalArgumentException("Efficiency must be strictly positive.");
        }
        this.value = value;
    }

    /**
     * Returns the string representation of the efficiency.
     *
     * @return the value as a string.
     */
    @Override
    public String toString() {
        return String.valueOf(this.value);
    }
}
