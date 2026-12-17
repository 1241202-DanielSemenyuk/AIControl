package eapli.aisafe.enginemodelmanagement.domain;

import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;

import java.util.Objects;

/**
 * Represents an aircraft engine model.
 * <p>
 * This is an Aggregate Root in the engine model management domain.
 * It combines motorization type, power, fuel specification, and efficiency.
 * It maintains a reference to the Manufacturer aggregate, following DDD principles
 * of loose coupling between aggregates with no cascade operations.
 */
@Entity
@Table(name = "T_EngineModel", uniqueConstraints = {
        @UniqueConstraint(name = "uk_engine_model_name_manufacturer", columnNames = {"name", "manufacturer_id"})
})
public class EngineModel implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    @AttributeOverride(name = "name", column = @Column(name = "name", nullable = false))
    private final EngineModelName name;

    @ManyToOne(optional = false)
    @JoinColumn(name = "manufacturer_id", nullable = false)
    private final Manufacturer manufacturer;

    @Embedded
    private final EngineModelMotorization motorization;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "power", nullable = false))
    private final Power power;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "name", column = @Column(name = "fuel_name", nullable = false)),
            @AttributeOverride(name = "density", column = @Column(name = "fuel_density", nullable = false)),
            @AttributeOverride(name = "specificEnergy", column = @Column(name = "fuel_specific_energy", nullable = false))
    })
    private final FuelSpecification fuelSpecification;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "efficiency", nullable = false))
    private final Efficiency efficiency;

    protected EngineModel() {
        // for ORM
        this.name = null;
        this.manufacturer = null;
        this.motorization = null;
        this.power = null;
        this.fuelSpecification = null;
        this.efficiency = null;
    }

    private EngineModel(final EngineModelName name, final Manufacturer manufacturer, final EngineModelMotorization motorization, final Power power,
                        final FuelSpecification fuelSpecification,
                        final Efficiency efficiency) {

        this.name = Objects.requireNonNull(name);
        this.manufacturer = Objects.requireNonNull(manufacturer);
        this.motorization = Objects.requireNonNull(motorization);
        this.power = Objects.requireNonNull(power);
        this.fuelSpecification = Objects.requireNonNull(fuelSpecification);
        this.efficiency = Objects.requireNonNull(efficiency);
    }

    /**
     * Factory method to create a new EngineModel.
     *
     * @param name         the name of the engine model.
     * @param manufacturer the manufacturer of the engine.
     * @param type         the motorization type.
     * @param power        the power value.
     * @param fuel         the fuel specification.
     * @param efficiency   the efficiency value.
     * @return a new EngineModel instance.
     */
    public static EngineModel create(final String name, final Manufacturer manufacturer, final EngineMotorizationType type, final double power, final FuelSpecification fuel,
                                      final double efficiency) {

        return new EngineModel(new EngineModelName(name), manufacturer, new EngineModelMotorization(type), new Power(power),
                fuel, new Efficiency(efficiency));
    }

    /**
     * Returns the name of the engine model.
     *
     * @return the engine model name.
     */
    public EngineModelName name() {
        return name;
    }

    /**
     * Returns the manufacturer of this engine model.
     *
     * @return the manufacturer aggregate.
     */
    public Manufacturer manufacturer() {
        return manufacturer;
    }

    @Override
    public boolean sameAs(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof EngineModel that)) {
            return false;
        }
        return identity() != null && Objects.equals(identity(), that.identity());
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof EngineModel that)) {
            return false;
        }

        if(that.name == null || that.manufacturer == null) {
            return false;
        }

        return that.name.equals(this.name) && that.manufacturer.equals(this.manufacturer);
    }

    /**
     * Returns the power of the engine model.
     *
     * @return the power value object.
     */
    public Power power() {
        return power;
    }

    /**
     * Returns the fuel specification of the engine model.
     *
     * @return the fuel specification value object.
     */
    public FuelSpecification fuelSpecification() {
        return fuelSpecification;
    }

    /**
     * Returns the efficiency of the engine model.
     *
     * @return the efficiency value object.
     */
    public Efficiency efficiency() {
        return efficiency;
    }

    /**
     * Returns the motorization details of the engine model.
     *
     * @return the motorization value object.
     */
    public EngineModelMotorization motorization() {
        return motorization;
    }

    /**
     * Returns the identity of this engine model (database ID).
     *
     * @return the id of the engine model.
     */
    @Override
    public Long identity() {
        return id;
    }

    @Override
    public String toString() {
        return String.format("%s - %s", this.manufacturer.toString(), this.name.toString());
    }
}
