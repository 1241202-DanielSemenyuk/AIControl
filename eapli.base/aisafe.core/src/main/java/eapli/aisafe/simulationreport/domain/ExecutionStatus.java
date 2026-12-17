package eapli.aisafe.simulationreport.domain;

import eapli.framework.domain.model.DomainEntity;
import eapli.framework.domain.model.DomainEntities;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
public class ExecutionStatus implements DomainEntity<Long> {

    private static final String SAFETY_VIOLATION = "SAFETY VIOLATION DETECTED";
    private static final String NO_VIOLATIONS = "NO VIOLATIONS DETECTED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long pk;

    @Column(nullable = false)
    private final String status;

    @Column(nullable = false)
    private final String description;

    @ElementCollection
    @CollectionTable(name = "involved_flights", joinColumns = @JoinColumn(name = "execution_status_id"))
    private final List<FlightID> involvedFlights = new ArrayList<>();

    protected ExecutionStatus() {
        this.status = null;
        this.description = null;
    }

    public ExecutionStatus(final String status, final String description, final List<FlightID> involvedFlights) {
        Preconditions.nonNull(status, "Status cannot be null.");
        Preconditions.nonNull(description, "Description cannot be null.");
        Preconditions.nonNull(involvedFlights, "Involved flights list cannot be null.");

        Preconditions.ensure(status.equals(SAFETY_VIOLATION) || status.equals(NO_VIOLATIONS),
                "Status must be 'SAFETY VIOLATION DETECTED' or 'NO VIOLATIONS DETECTED'.");

        this.status = status;
        this.description = description;
        this.involvedFlights.addAll(involvedFlights);
    }

    public List<FlightID> involvedFlights() {
        return Collections.unmodifiableList(involvedFlights);
    }

    public String status() {
        return status;
    }

    public String description() {
        return description;
    }

    public boolean hasSafetyViolation() {
        return SAFETY_VIOLATION.equals(status);
    }

    @Override
    public boolean sameAs(Object other) {
        return DomainEntities.areEqual(this, other);
    }

    @Override
    public Long identity() {
        return pk;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ExecutionStatus)) return false;
        ExecutionStatus that = (ExecutionStatus) o;
        return Objects.equals(pk, that.pk);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pk);
    }
}
