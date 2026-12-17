package eapli.aisafe.flightRoute.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import java.util.regex.Pattern;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Embeddable
public class Schedule implements ValueObject {

	private String weekDay;
	private LocalTime time;

	protected Schedule() {
		// for JPA
	}

	public Schedule(final DayOfWeek weekDay, final int hour, final int minute) {
		if (weekDay == null) {
			throw new IllegalArgumentException("Week day cannot be null.");
		}
		validateTime(hour, minute);
		this.weekDay = weekDay.name();
		this.time = LocalTime.of(hour, minute);
	}

	public Schedule(final LocalDate specificDate, final int hour, final int minute) {
		if (specificDate == null) {
			throw new IllegalArgumentException("Specific date cannot be null.");
		}
		validateTime(hour, minute);
		this.weekDay = specificDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		this.time = LocalTime.of(hour, minute);
	}

	private void validateTime(final int hour, final int minute) {
		if (hour < 0 || hour > 23) {
			throw new IllegalArgumentException("Hour must be between 0 and 23.");
		}
		if (minute < 0 || minute > 59) {
			throw new IllegalArgumentException("Minute must be between 0 and 59.");
		}
	}

	public boolean isCharter() {
		return weekDay != null && weekDay.contains("/");
	}

	public boolean isRegular() {
		return !isCharter();
	}

	public DayOfWeek weekDay() {
		if (isCharter()) return null;
		return DayOfWeek.valueOf(this.weekDay);
	}

	public LocalDate specificDate() {
		if (isRegular()) return null;
		return LocalDate.parse(this.weekDay, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}

	public LocalTime time() {
		return this.time;
	}

	public int hour() {
		return this.time.getHour();
	}

	public int minute() {
		return this.time.getMinute();
	}

	@Override
	public boolean equals(final Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}
		final Schedule other = (Schedule) obj;
		return Objects.equals(weekDay, other.weekDay) && Objects.equals(time, other.time);
	}

	@Override
	public int hashCode() {
		return Objects.hash(weekDay, time);
	}

	@Override
	public String toString() {
		return this.weekDay + " " + this.time;
	}

	public static Schedule fromString(final String s) {
		if (s == null || s.trim().isEmpty()) {
			throw new IllegalArgumentException("Schedule string cannot be null or empty");
		}

		final String[] parts = s.trim().split("\\s+");
		if (parts.length < 2) {
			throw new IllegalArgumentException("Schedule must contain weekday/date and time, e.g. 'MONDAY 10:30' or '15/06/2026 14:30'");
		}

		boolean isCharter = parts[0].contains("/");
		DayOfWeek day = null;
		LocalDate date = null;

		if (isCharter) {
			try {
				date = LocalDate.parse(parts[0], DateTimeFormatter.ofPattern("dd/MM/yyyy"));
			} catch (DateTimeParseException ex) {
				throw new IllegalArgumentException("Invalid date format: " + parts[0] + " (expected dd/MM/yyyy)");
			}
		} else {
			try {
				day = DayOfWeek.valueOf(parts[0].toUpperCase());
			} catch (final IllegalArgumentException ex) {
				throw new IllegalArgumentException("Invalid weekday: " + parts[0]);
			}
		}

		final String timePart = parts[1];
		final int hour;
		final int minute;
		if (timePart.contains(":")) {
			final String[] hm = timePart.split(":");
			if (hm.length != 2) {
				throw new IllegalArgumentException("Invalid time format: " + timePart);
			}
			hour = Integer.parseInt(hm[0]);
			minute = Integer.parseInt(hm[1]);
		} else if (parts.length >= 3) {
			hour = Integer.parseInt(parts[1]);
			minute = Integer.parseInt(parts[2]);
		} else {
			throw new IllegalArgumentException("Unable to parse schedule time: " + s);
		}

		if (isCharter) {
			return new Schedule(date, hour, minute);
		} else {
			return new Schedule(day, hour, minute);
		}
	}
}
