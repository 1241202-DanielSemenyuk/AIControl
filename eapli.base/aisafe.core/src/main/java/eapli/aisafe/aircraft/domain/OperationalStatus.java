package eapli.aisafe.aircraft.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;

@Embeddable
@EqualsAndHashCode
public class OperationalStatus implements ValueObject, Comparable<OperationalStatus> {

    private final String status;

    protected OperationalStatus() {
        this.status = null;
    }

    public OperationalStatus(final String status){
        if (status == null) {
            throw new IllegalArgumentException("OperationalStatus cannot be null.");
        }
        if (!status.equals("ACTIVE") && !status.equals("RETIRED")) {
            throw new IllegalArgumentException("OperationalStatus has to be either ACTIVE or RETIRED.");
        }
        this.status = status;
    }

    public String status() {
        return status;
    }

    @Override
    public String toString() {
        return this.status;
    }

    @Override
    public int compareTo(final OperationalStatus other) {
        return this.status.compareTo(other.status);
    }
}