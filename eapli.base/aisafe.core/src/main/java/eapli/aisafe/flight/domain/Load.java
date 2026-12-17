package eapli.aisafe.flight.domain;

import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing flight load (passengers and cargo weight in kg).
 */
@Embeddable
public class Load {
	private final int passengers;
	private final double cargoKg;

	protected Load(){
		this.passengers = 0;
		this.cargoKg = 0.0;
	}

	public Load(final int passengers, final double cargoKg) {
		if (passengers < 0) throw new IllegalArgumentException("Passengers cannot be negative");
		if (cargoKg < 0) throw new IllegalArgumentException("Cargo weight cannot be negative");
		this.passengers = passengers;
		this.cargoKg = cargoKg;
	}

	public int passengers() {
		return passengers;
	}

	public double cargoKg() {
		return cargoKg;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) return true;
		if (!(o instanceof Load)) return false;
		Load load = (Load) o;
		return passengers == load.passengers && Double.compare(load.cargoKg, cargoKg) == 0;
	}

	@Override
	public int hashCode() {
		return Objects.hash(passengers, cargoKg);
	}

	@Override
	public String toString() {
		return "Load{" + "passengers=" + passengers + ", cargoKg=" + cargoKg + '}';
	}
}
