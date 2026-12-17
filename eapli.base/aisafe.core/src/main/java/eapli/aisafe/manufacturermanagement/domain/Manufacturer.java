package eapli.aisafe.manufacturermanagement.domain;

import eapli.aisafe.countrymanagement.domain.Country;
import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Table;

import java.util.Objects;

/**
 * Represents an aircraft engine manufacturer.
 * <p>
 * This is an Aggregate Root in the manufacturer management domain.
 * It maintains a reference to the Country aggregate, following DDD principles
 * of loose coupling between aggregates with no cascade operations.
 */
@Entity
@Table(name = "T_Manufacturer")
public class Manufacturer implements AggregateRoot<Long> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    @AttributeOverride(name = "name", column = @Column(name = "name", nullable = false, unique = true))
    private ManufacturerName name;

    @ManyToOne(optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;

    protected Manufacturer() {
        // for ORM
    }

    private Manufacturer(final ManufacturerName name, final Country country) {
        this.name = Objects.requireNonNull(name);
        this.country = Objects.requireNonNull(country);
    }

    /**
     * Factory method to create a new Manufacturer.
     *
     * @param name the name of the manufacturer.
     * @param country the country where the manufacturer is located.
     * @return a new Manufacturer instance.
     */
    public static Manufacturer create(final String name, final Country country) {
        return new Manufacturer(new ManufacturerName(name), country);
    }

    /**
     * Returns the name of the manufacturer.
     *
     * @return the manufacturer name.
     */
    public ManufacturerName name() {
        return this.name;
    }

    /**
     * Returns the country associated with this manufacturer.
     *
     * @return the country.
     */
    public Country country() {
        return this.country;
    }

    @Override
    public boolean sameAs(final Object other) {
        if (this == other) return true;
        if (!(other instanceof Manufacturer that)) return false;
        return identity() != null && Objects.equals(identity(), that.identity());
    }

    /**
     * Returns the identity of this manufacturer (database ID).
     *
     * @return the id of the manufacturer.
     */
    @Override
    public Long identity() {
        return this.id;
    }

    @Override
    public String toString() {
        return this.name.toString();
    }
}
