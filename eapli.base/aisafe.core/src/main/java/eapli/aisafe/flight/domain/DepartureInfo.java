package eapli.aisafe.flight.domain;

import jakarta.persistence.Embeddable;

import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * Value object that encapsulates departure information for a flight leg.
 */
@Embeddable
public class DepartureInfo {
	private final String airportCode; // ICAO or IATA depending on context
	private final ZonedDateTime dateTime;

	protected DepartureInfo() {
		this.airportCode = null;
		this.dateTime = null;
	}

	public DepartureInfo(final String airportCode, final ZonedDateTime dateTime) {
		if (airportCode == null || airportCode.trim().isEmpty()) {
			throw new IllegalArgumentException("Airport code cannot be null or empty");
		}
		if (dateTime == null) {
			throw new IllegalArgumentException("Departure date/time cannot be null");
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
		if (!(o instanceof DepartureInfo)) return false;
		DepartureInfo that = (DepartureInfo) o;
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
