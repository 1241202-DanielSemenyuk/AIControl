package eapli.aisafe.countrymanagement.domain;

import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;
import java.util.Objects;

/**
 * Represents a Country in the system.
 * <p>
 * This is an Aggregate Root in the country management domain.
 */
@Entity
@Table(name = "T_Country")
public class Country implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long pk;

    @Embedded
    @AttributeOverride(name = "code", column = @Column(name = "itu_code", nullable = false, unique = true))
    private ITUCode ituCode;

    @Embedded
    @AttributeOverride(name = "name", column = @Column(name = "name", nullable = false, unique = true))
    private CountryName name;

    protected Country() {
        // for ORM
    }

    public Country(final ITUCode ituCode, final CountryName name) {
        this.ituCode = Objects.requireNonNull(ituCode);
        this.name = Objects.requireNonNull(name);
    }

    /**
     * Factory method to create a new Country from strings.
     *
     * @param ituCode the ITU code of the country.
     * @param name the name of the country.
     * @return a new Country instance.
     */
    public static Country create(final String ituCode, final String name) {
        return new Country(new ITUCode(ituCode), new CountryName(name));
    }

    public static Country create(final ITUCode ituCode, final String name) {
        return new Country(ituCode, new CountryName(name));
    }

    public CountryName name() {
        return this.name;
    }

    public ITUCode ituCode() {
        return this.ituCode;
    }

    public Long pk() {
        return this.pk;
    }

    @Override
    public boolean sameAs(final Object other) {
        if (this == other) return true;
        if (!(other instanceof Country that)) return false;
        return ituCode() != null && Objects.equals(ituCode(), that.ituCode());
    }

    /**
     * Returns the persistence identity of this country (database ID).
     */
    @Override
    public Long identity() {
        return this.pk;
    }

    @Override
    public String toString() {
        return this.name.toString();
    }
}