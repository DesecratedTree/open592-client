package com.jagex.game.runetek5.client.script;

import java.util.Calendar;
import java.util.TimeZone;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScriptCalendarTest {

	private static final long DAY_MILLIS = 86400000L;

	@Test
	void elapsedTimeHelpersUseMinuteAndRuneDayOffsets() {
		assertEquals(0, ScriptCalendar.minutes(0L));
		assertEquals(0, ScriptCalendar.minutes(59999L));
		assertEquals(1, ScriptCalendar.minutes(60000L));
		assertEquals(-11745, ScriptCalendar.runeDay(0L));
		assertEquals(0, ScriptCalendar.runeDay(11745L * DAY_MILLIS));
		assertEquals(1, ScriptCalendar.runeDay(11746L * DAY_MILLIS));
	}

	@Test
	void dateConversionUsesTwelveNoonAndRuneDayEpoch() {
		Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
		assertEquals(0, ScriptCalendar.dateToRuneDay(calendar, 2002, Calendar.FEBRUARY, 27));
		assertEquals(1, ScriptCalendar.dateToRuneDay(calendar, 2002, Calendar.FEBRUARY, 28));
		assertEquals(-11745, ScriptCalendar.dateToRuneDay(calendar, 1970, Calendar.JANUARY, 1));
	}

	@Test
	void yearReadsCalendarYearFromMillis() {
		Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
		assertEquals(1970, ScriptCalendar.year(0L, calendar));
		assertEquals(2002, ScriptCalendar.year(11745L * DAY_MILLIS, calendar));
	}

	@Test
	void formatDateUsesRuneDayEpochAndMonthNames() {
		Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
		assertEquals("27-Feb-2002", ScriptCalendar.formatDate(0, calendar));
		assertEquals("28-Feb-2002", ScriptCalendar.formatDate(1, calendar));
		assertEquals("1-Jan-1970", ScriptCalendar.formatDate(-11745, calendar));
	}

	@Test
	void leapYearHandlesNegativeAndGregorianRules() {
		assertTrue(ScriptCalendar.leapYear(-1));
		assertFalse(ScriptCalendar.leapYear(-2));
		assertTrue(ScriptCalendar.leapYear(-5));
		assertTrue(ScriptCalendar.leapYear(1580));
		assertFalse(ScriptCalendar.leapYear(1581));
		assertFalse(ScriptCalendar.leapYear(1582));
		assertTrue(ScriptCalendar.leapYear(1584));
		assertTrue(ScriptCalendar.leapYear(1600));
		assertFalse(ScriptCalendar.leapYear(1700));
		assertFalse(ScriptCalendar.leapYear(1900));
		assertTrue(ScriptCalendar.leapYear(2000));
		assertTrue(ScriptCalendar.leapYear(2004));
		assertFalse(ScriptCalendar.leapYear(2001));
	}
}
