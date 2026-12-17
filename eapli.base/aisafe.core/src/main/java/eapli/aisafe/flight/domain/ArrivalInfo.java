package eapli.aisafe.flight.domain;

import jakarta.persistence.Embeddable;

import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * Value object that encapsulates arrival information for a flight leg.
 */
@Embeddable
public class ArrivalInfo {
	private final String airportCode;
	private final ZonedDateTime dateTime;

	protected ArrivalInfo(){
		this.airportCode = null;
		this.dateTime = null;
	}
	public ArrivalInfo(final String airportCode, final ZonedDateTime dateTime) {
		if (airportCode == null || airportCode.trim().isEmpty()) {
			throw new IllegalArgumentException("Airport code cannot be null or empty");
		}
		if (dateTime == null) {
			throw new IllegalArgumentException("Arrival date/time cannot be null");
		}
		this.airportCode = airportCode.trim().toUpperCase();
		this.dateTime = dateTime;
	}

	public String airportCode() {
		return airportCode;
	}

	public ZonedDateTime dateTime() {
		return dateTime;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) return true;
		if (!(o instanceof ArrivalInfo)) return false;
		ArrivalInfo that = (ArrivalInfo) o;
		return Objects.equals(airportCode, that.airportCode) && Objects.equals(dateTime, that.dateTime);
	}

	@Override
	public int hashCode() {
		return Objects.hash(airportCode, dateTime);
	}

	@Override
	public String toString() {
		return airportCode + " @ " + dateTime;
	}
}
