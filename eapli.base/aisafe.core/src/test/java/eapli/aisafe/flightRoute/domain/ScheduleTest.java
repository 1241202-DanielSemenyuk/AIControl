package eapli.aisafe.flightRoute.domain;

import java.time.LocalDate;

import org.junit.Test;

import java.time.DayOfWeek;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class ScheduleTest {

	@Test
	public void ensureScheduleCanBeParsedFromString() {
		final Schedule schedule = Schedule.fromString("Monday 08:30");

		assertNotNull(schedule);
		assertEquals(DayOfWeek.MONDAY, schedule.weekDay());
		assertEquals(8, schedule.hour());
		assertEquals(30, schedule.minute());
		assertEquals(true, schedule.isRegular());
		assertEquals(false, schedule.isCharter());
	}

	@Test
	public void ensureScheduleCanBeParsedFromCharterString() {
		final Schedule schedule = Schedule.fromString("15/06/2026 14:30");

		assertNotNull(schedule);
		assertEquals(LocalDate.of(2026, 6, 15), schedule.specificDate());
		assertEquals(14, schedule.hour());
		assertEquals(30, schedule.minute());
		assertEquals(true, schedule.isCharter());
		assertEquals(false, schedule.isRegular());
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureScheduleRejectsInvalidWeekday() {
		Schedule.fromString("FUNDAY 08:30");
	}

	@Test(expected = IllegalArgumentException.class)
	public void ensureScheduleRejectsMissingTime() {
		Schedule.fromString("MONDAY");
	}
}
