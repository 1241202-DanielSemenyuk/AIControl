package eapli.aisafe.simulationreport.domain;

import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.domain.model.DomainEntities;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;
import java.util.*;

@Entity
public class FlightSimulationReport implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long pk;

    @Embedded
    private DateAdded dateAdded;

    @Embedded
    private NumberOfFlights numberOfFlights;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "report_pk")
    private List<ExecutionStatus> executionStatuses = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "simulation_trajectory", joinColumns = @JoinColumn(name = "report_pk"))
    @MapKeyColumn(name = "position")
    private Map<Position, Timestamp> trajectory = new HashMap<>();

    @Embedded
    private SimulationDecision decision;

    protected FlightSimulationReport() {
    }

    public FlightSimulationReport(final DateAdded dateAdded,
                                  final NumberOfFlights numberOfFlights,
                                  final List<ExecutionStatus> executionStatuses,
                                  final Map<Position, Timestamp> trajectory,
                                  final SimulationDecision decision) {

        Preconditions.nonNull(dateAdded, "Date added is required.");
        Preconditions.nonNull(numberOfFlights, "Number of flights is required.");
        Preconditions.nonNull(executionStatuses, "Execution statuses list is required.");
        Preconditions.nonNull(trajectory, "Trajectory map is required.");
        Preconditions.nonNull(decision, "Simulation decision is required.");

        Preconditions.ensure(executionStatuses.size() <= numberOfFlights.toInt(),
                "The number of execution statuses cannot exceed the total number of flights.");

        this.dateAdded = dateAdded;
        this.numberOfFlights = numberOfFlights;
        this.decision = decision;
        this.executionStatuses.addAll(executionStatuses);
        this.trajectory.putAll(trajectory);
    }

    @Override
    public boolean sameAs(Object other) {
        return DomainEntities.areEqual(this, other);
    }

    @Override
    public Long identity() {
        return this.pk;
    }

    public DateAdded dateAdded() {
        return this.dateAdded;
    }

    public NumberOfFlights numberOfFlights() {
        return this.numberOfFlights;
    }

    public List<ExecutionStatus> executionStatuses() {
        return Collections.unmodifiableList(this.executionStatuses);
    }

    public Map<Position, Timestamp> trajectory() {
        return Collections.unmodifiableMap(this.trajectory);
    }

    public SimulationDecision decision() {
        return this.decision;
    }
}