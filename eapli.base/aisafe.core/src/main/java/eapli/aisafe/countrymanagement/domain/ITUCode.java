package eapli.aisafe.countrymanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * ITU code (business identifier) for a Country.
 */
@Embeddable
@EqualsAndHashCode
@Getter
public class ITUCode implements ValueObject {

	private final String code;

	protected ITUCode() {
		// for ORM
		this.code = null;
	}

	public ITUCode(final String code) {
		if (code == null || code.trim().isEmpty()) {
			throw new IllegalArgumentException("ITU code cannot be null or empty.");
		}

		final String normalized = code.trim().toUpperCase();

		// Minimal invariant: 2 alphabetic letters (matches current bootstrap values like PT/ES).
		if (!normalized.matches("^[A-Z]{2}$")) {
			throw new IllegalArgumentException("ITU code must have exactly 2 letters.");
		}

		this.code = normalized;
	}

	public String code() {
		return this.code;
	}

	@Override
	public String toString() {
		return this.code;
	}
}


