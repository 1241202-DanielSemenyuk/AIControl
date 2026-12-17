package eapli.aisafe.flightRoute.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class LoadType implements ValueObject {

	public enum Type {
		MIXED,
		PASSENGERS_ONLY,
		CARGO_ONLY
	}

	private String type;

	protected LoadType() {
		// for JPA
	}

	public LoadType(final Type type) {
		if (type == null) {
			throw new IllegalArgumentException("Load type cannot be null.");
		}

		this.type = type.name();
	}

	public Type type() {
		return Type.valueOf(this.type);
	}

	public String value() {
		return this.type;
	}

	@Override
	public boolean equals(final Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof LoadType other)) {
			return false;
		}
		return Objects.equals(type, other.type);
	}

	@Override
	public int hashCode() {
		return Objects.hash(type);
	}

	@Override
	public String toString() {
		return this.type;
	}
}

