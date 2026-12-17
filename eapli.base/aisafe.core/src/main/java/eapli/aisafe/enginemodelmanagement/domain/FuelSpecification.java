package eapli.aisafe.enginemodelmanagement.domain;

import eapli.aisafe.util.TextNormalizer;
import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value Object representing a fuel's technical specifications.
 */
@Embeddable
public class FuelSpecification implements ValueObject {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private double density;

    @Column(nullable = false)
    private double specificEnergy;

    protected FuelSpecification() {
        this.name = null;
        this.density = 0;
        this.specificEnergy = 0;
    }

    /**
     * Constructs a new FuelSpecification value object.
     *
     * @param name           the name of the fuel.
     * @param density        the density of the fuel.
     * @param specificEnergy the specific energy of the fuel.
     * @throws IllegalArgumentException if the name is null/empty or density/energy are non-positive.
     */
    public FuelSpecification(final String name, final double density, final double specificEnergy) {
        if (TextNormalizer.trim(name) == null || TextNormalizer.trim(name).isEmpty()) {
            throw new IllegalArgumentException("Fuel name cannot be null or empty.");
        }
        if (density <= 0) {
            throw new IllegalArgumentException("Fuel density must be strictly positive.");
        }
        if (specificEnergy <= 0) {
            throw new IllegalArgumentException("Fuel specific energy must be strictly positive.");
        }

        this.name = name.trim();
        this.density = density;
        this.specificEnergy = specificEnergy;
    }

    /**
     * Returns the name of the fuel.
     *
     * @return the fuel name.
     */
    public String name() {
        return this.name;
    }

    /**
     * Returns the density of the fuel.
     *
     * @return the density value.
     */
    public double density() {
        return this.density;
    }

    /**
     * Returns the specific energy of the fuel.
     *
     * @return the specific energy value.
     */
    public double specificEnergy() {
        return this.specificEnergy;
    }

    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof FuelSpecification that)) {
            return false;
        }
        return Double.compare(that.density, density) == 0
                && Double.compare(that.specificEnergy, specificEnergy) == 0
                && Objects.equals(TextNormalizer.lowerTrim(name), TextNormalizer.lowerTrim(that.name));
    }

    @Override
    public int hashCode() {
        return Objects.hash(TextNormalizer.lowerTrim(name), density, specificEnergy);
    }

    /**
     * Returns the string representation of the fuel (its name).
     *
     * @return the name.
     */
    @Override
    public String toString() {
        return this.name;
    }
}
