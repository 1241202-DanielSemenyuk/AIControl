package eapli.aisafe.aircraft.domain;

import java.time.LocalDate;

import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.domain.model.DomainEntities;
import jakarta.persistence.*;

import java.time.Period;

@Entity
@Table(name = "T_Aircraft")
public class Aircraft implements AggregateRoot<AircraftRegistration> {

    private static final long serialVersionUID = 1L;

    // The Business Identity acts as the primary key
    @EmbeddedId
    private AircraftRegistration registration;

    // Unidirectional associations to external Aggregates
    @ManyToOne(optional = false)
    private AirTransportCompany company;

    @ManyToOne(optional = false)
    private AircraftModel model;

    @ManyToOne(optional = false)
    private EngineModel engine;

    @ManyToOne(optional = false)
    private Country country;

    // Internal Value Objects
    @Embedded
    private CabinConfiguration cabinConfiguration;

    @Embedded
    private ManufacturingDate manufacturingDate;

    @Embedded
    private OperationalStatus status;

    protected Aircraft() {
        // Empty constructor strictly required by JPA ORM
    }

    /**
     * Full constructor for Aircraft.
     */
    public Aircraft(final AircraftRegistration registration, final AirTransportCompany company,
                    final AircraftModel model, final EngineModel engine, final Country country,
                    final CabinConfiguration cabinConfiguration, final ManufacturingDate manufacturingDate) {

        // 1. Structural Validations (Null checks)
        if (registration == null || company == null || model == null || engine == null ||
                country == null || cabinConfiguration == null || manufacturingDate == null) {
            throw new IllegalArgumentException("None of the aircraft attributes can be null.");
        }

        // 2. CRITICAL INVARIANT (AC6): Engine must be compatible with the selected model
        // We use the Information Expert pattern to ask the model if it supports this engine
        if (!model.compatibleEngines().contains(engine)) {
            throw new IllegalArgumentException("The selected engine is not compatible with the aircraft model.");
        }

        // 3. CRITICAL INVARIANT (AC2): Total seats cannot exceed model maximum capacity
        if (cabinConfiguration.totalSeats() > model.maxPassengerCapacity()) {
            throw new IllegalArgumentException("Cabin configuration exceeds the maximum capacity of the aircraft model.");
        }

        // Assigning values
        this.registration = registration;
        this.company = company;
        this.model = model;
        this.engine = engine;
        this.country = country;
        this.cabinConfiguration = cabinConfiguration;
        this.manufacturingDate = manufacturingDate;

        // 4. Default State (AC5): The aircraft possesses an ACTIVE status upon creation
        this.status = new OperationalStatus("ACTIVE");
    }

    /**
     * Retires the aircraft from the active fleet.
     */
    public void decommission() {
        this.status = new OperationalStatus("RETIRED");
    }

    public CabinConfiguration cabinConfiguration() {
        return this.cabinConfiguration;
    }

    public AirTransportCompany company() {
        return this.company;
    }

    public OperationalStatus operationalStatus() {
        return this.status;
    }

    public AircraftModel model() {
        return this.model;
    }

    public EngineModel engine() {
        return this.engine;
    }

    public ManufacturingDate manufacturingDate() {
        return this.manufacturingDate;
    }

    public int age() {
        return Period.between(manufacturingDate.date(), LocalDate.now()).getYears();
    }

    public boolean isDecomissined(){
        return this.status.status().equals("RETIRED");
    }

    @Override
    public AircraftRegistration identity() {
        return this.registration;
    }

    @Override
    public boolean sameAs(final Object other) {
        if (!(other instanceof Aircraft)) {
            return false;
        }
        final Aircraft that = (Aircraft) other;
        if (this == that) {
            return true;
        }
        return identity().equals(that.identity());
    }

    @Override
    public boolean equals(final Object o) {
        return DomainEntities.areEqual(this, o);
    }

    @Override
    public int hashCode() {
        return DomainEntities.hashCode(this);
    }
}