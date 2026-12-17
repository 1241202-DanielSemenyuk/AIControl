package eapli.aisafe.flightRoute.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

import java.beans.ConstructorProperties;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Objects;

@Embeddable
public class ActivationDate implements ValueObject {

	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/uuuu")
			.withResolverStyle(ResolverStyle.STRICT);

	private LocalDate date;

	protected ActivationDate() {
		// for JPA
	}


	@ConstructorProperties({"date"})
	public ActivationDate(final String date) {
		this.date = parse(date);
	}

	@ConstructorProperties({"date"})
	public ActivationDate(final LocalDate date) {
		if (date == null) {
			throw new IllegalArgumentException("Activation date cannot be null");
		}

		this.date = date;
	}

	public LocalDate date() {
		return this.date;
	}

	@Override
	public String toString() {
		return FORMATTER.format(this.date);
	}

	@Override
	public boolean equals(final Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}
		final ActivationDate other = (ActivationDate) obj;
		return Objects.equals(date, other.date);
	}

	@Override
	public int hashCode() {
		return Objects.hash(date);
	}

	private LocalDate parse(final String date) {
		if (date == null || date.trim().isEmpty()) {
			throw new IllegalArgumentException("Activation date cannot be null or empty");
		}

		try {
			return LocalDate.parse(date.trim(), FORMATTER);
		} catch (final DateTimeParseException e) {
			throw new IllegalArgumentException("Activation date must follow the format dd/MM/yyyy", e);
		}
	}
}
