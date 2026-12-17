package eapli.aisafe.flight.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.util.Objects;

/**
 * Value object representing the state of a flight plan.
 */
@Embeddable
public class FlightPlanState implements ValueObject {
	@Enumerated(EnumType.STRING)
	private final State state;

	public enum State {

		DRAFT, APPROVED, REJECTED;

		public static State fromString(String s) {
			return State.valueOf(s.toUpperCase());
		}

		public String state() {
			return this.toString();
		}
	}

	protected FlightPlanState() {
		this.state = null;
	}

	public FlightPlanState(final State state) {
		if (state == null) {
			throw new IllegalArgumentException("Flight plan state cannot be null.");
		}
		this.state = state;
	}

	public String value() {
		return state.toString();
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;
		if (!(o instanceof FlightPlanState))
			return false;
		FlightPlanState that = (FlightPlanState) o;
		return state == that.state;
	}

	@Override
	public int hashCode() {
		return Objects.hash(state);
	}

	@Override
	public String toString() {
		return state.name();
	}
}
