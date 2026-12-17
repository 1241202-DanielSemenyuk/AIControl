package eapli.aisafe.flight.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value Object that represents a flight designator.
 * Format: XXNNNN[A] where XX = 2 letters airline designator,
 * NNNN = 1-4 digits flight number, optional single-letter suffix.
 */
@Embeddable
public class FlightDesignator implements ValueObject, Comparable<FlightDesignator> {
	private final String designator;

	protected FlightDesignator(){ this.designator = null;}

	public FlightDesignator(final String designator) {
		if (designator == null) throw new IllegalArgumentException("Designator cannot be null");

		final String normalized = designator.trim().toUpperCase();

		if (!normalized.matches("^[A-Z]{2}\\d{1,4}[A-Z]?$")) {
			throw new IllegalArgumentException("Invalid flight designator format: " + designator);
		}

		this.designator = normalized;
	}

	public String designator() {
		return designator;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) return true;
		if (!(o instanceof FlightDesignator)) return false;
		FlightDesignator that = (FlightDesignator) o;
		return Objects.equals(designator, that.designator);
	}

	@Override
	public int hashCode() {
		return Objects.hash(designator);
	}

	@Override
	public String toString() {
		return designator;
	}

    @Override
    public int compareTo(FlightDesignator o) {
        if(o.designator.equals(this.designator)){
            return 0;
        }else{ return -1;}
    }
}
