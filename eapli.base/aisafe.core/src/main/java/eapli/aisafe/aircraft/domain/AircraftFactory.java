package eapli.aisafe.aircraft.domain;

import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import eapli.aisafe.aircraft.domain.ManufacturingDate;
import eapli.framework.domain.model.DomainFactory;

import java.time.LocalDate;

/**
 * Factory/Builder for the Aircraft entity.
 * Encapsulates the complexity of its creation, the instantiation of Value Objects,
 * and rigorously enforces the Critical Local Invariants (AC2, AC6) before building the Aggregate Root.
 */
public class AircraftFactory implements DomainFactory<Aircraft> {

    private AircraftRegistration registration;
    private CabinConfiguration cabinConfiguration;
    private ManufacturingDate manufacturingDate;

    private AirTransportCompany company;
    private AircraftModel model;
    private EngineModel engine;
    private Country country;

    /**
     * Receives the basic data types from the Controller and converts them into Value Objects.
     *
     * @param registration the aircraft registration number
     * @param firstClassSeats number of first class seats
     * @param businessClassSeats number of business class seats
     * @param economyClassSeats number of economy class seats
     * @param mfgDate the manufacturing date
     * @return the factory instance
     */
    public AircraftFactory withData(final String registration, final int firstClassSeats,
                                    final int businessClassSeats, final int economyClassSeats,
                                    final LocalDate mfgDate) {
        this.registration = new AircraftRegistration(registration);
        this.cabinConfiguration = new CabinConfiguration(firstClassSeats, businessClassSeats, economyClassSeats);
        this.manufacturingDate = new ManufacturingDate(mfgDate);
        return this;
    }

    /**
     * Associates the external Aggregates selected by the user or discovered in the session.
     *
     * @param company the air transport company that owns the aircraft
     * @param model the aircraft model
     * @param engine the assigned engine model
     * @param country the registration country
     * @return the factory instance
     */
    public AircraftFactory linkedTo(final AirTransportCompany company, final AircraftModel model,
                                    final EngineModel engine, final Country country) {
        this.company = company;
        this.model = model;
        this.engine = engine;
        this.country = country;
        return this;
    }

    /**
     * Builds the Aircraft instance.
     * Enforces all Structural and Local Invariants using the Information Expert pattern.
     *
     * @return the created Aircraft
     * @throws IllegalStateException if mandatory data is missing
     * @throws IllegalArgumentException if business invariants are violated
     */
    @Override
    public Aircraft build() {
        // 1. Preventive validation to ensure no null aggregates or VOs are passed to the Entity
        if (this.registration == null || this.cabinConfiguration == null || this.manufacturingDate == null ||
                this.company == null || this.model == null || this.engine == null || this.country == null) {
            throw new IllegalStateException("Missing mandatory data to build the Aircraft.");
        }

        // 2. Validate Local Invariant (AC6) - Engine Compatibility
        // The AircraftModel acts as the Information Expert of its own compatible engines list.
        if (!this.model.compatibleEngines().contains(this.engine)) {
            throw new IllegalArgumentException("The selected engine is not compatible with the aircraft model.");
        }

        // 3. Validate Local Invariant (AC2) - Maximum Seat Capacity
        // The total seats configured cannot exceed the model's structural maximum capacity.
        if (this.cabinConfiguration.totalSeats() > this.model.maxPassengerCapacity()) {
            throw new IllegalArgumentException("The total cabin seats exceed the model's maximum capacity.");
        }

        // 4. Create and return the valid Aggregate Root
        // Note: AC7 (Future Date validation) is already naturally enforced when instantiating the ManufacturingDate VO.
        return new Aircraft(this.registration, this.company, this.model, this.engine, this.country,
                this.cabinConfiguration, this.manufacturingDate);
    }
}