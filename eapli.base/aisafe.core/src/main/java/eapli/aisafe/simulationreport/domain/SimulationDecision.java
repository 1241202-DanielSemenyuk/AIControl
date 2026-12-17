package eapli.aisafe.simulationreport.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class SimulationDecision implements ValueObject {

    @Column(name = "simulation_decision")
    private final String value;

    protected SimulationDecision() {
        this.value = null;
    }

    public SimulationDecision(final String value) {
        Preconditions.nonNull(value, "Decision value cannot be null.");
        String normalizedValue = value.trim().toUpperCase();

        Preconditions.ensure(normalizedValue.equals("PASS") || normalizedValue.equals("FAIL"),
                "Decision must be either 'Pass' or 'Fail'.");

        this.value = normalizedValue;
    }

    public static SimulationDecision approved() {
        return new SimulationDecision("Pass");
    }

    public static SimulationDecision fail() {
        return new SimulationDecision("Fail");
    }

    public boolean isApproved() {
        return "PASS".equals(this.value);
    }

    public boolean isFailed() {
        return "FAIL".equals(this.value);
    }

    public boolean isAborted() {
        return isFailed();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SimulationDecision)) return false;
        SimulationDecision that = (SimulationDecision) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }

    public String value() {
        return this.value;
    }
}
