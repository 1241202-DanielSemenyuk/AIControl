package eapli.aisafe.registerweatherdata.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

@Embeddable
public class Date implements ValueObject {

	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/uuuu")
			.withResolverStyle(ResolverStyle.STRICT);

	private LocalDate date;

	protected Date() {
		// for ORM
	}

	public Date(final String date) {
		this.date = parse(date);
	}

	public Date(final LocalDate date) {
		if (date == null) {
			throw new IllegalArgumentException("Date cannot be null");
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
	public int hashCode() {
		return this.date == null ? 0 : this.date.hashCode();
	}

	@Override
	public boolean equals(final Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}
		final Date other = (Date) obj;
		return this.date != null ? this.date.equals(other.date) : other.date == null;
	}

	private LocalDate parse(final String date) {
		if (date == null || date.trim().isEmpty()) {
			throw new IllegalArgumentException("Date cannot be null or empty");
		}

		try {
			return LocalDate.parse(date.trim(), FORMATTER);
		} catch (final DateTimeParseException e) {
			throw new IllegalArgumentException("Date must follow the format dd/MM/yyyy", e);
		}
	}
}
