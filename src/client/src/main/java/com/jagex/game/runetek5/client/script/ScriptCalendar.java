package com.jagex.game.runetek5.client.script;

import java.util.Calendar;
import java.util.Date;
import org.openrs2.deob.annotation.OriginalMember;

/** Pure helpers for the game calendar script opcodes 4104 and 6300–6304. */
public final class ScriptCalendar {

	@OriginalMember(owner = "client!nr", name = "B", descriptor = "[Ljava/lang/String;")
	private static final String[] monthNames = new String[] { "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec" };

	private ScriptCalendar() {
	}

	public static int minutes(long millis) {
		return (int) (millis / 60000L);
	}

	public static int runeDay(long millis) {
		return (int) (millis / 86400000L) - 11745;
	}

	public static int dateToRuneDay(Calendar calendar, int year, int month, int day) {
		calendar.clear();
		calendar.set(Calendar.HOUR_OF_DAY, 12);
		calendar.set(year, month, day);
		return runeDay(calendar.getTimeInMillis());
	}

	public static int year(long millis, Calendar calendar) {
		calendar.clear();
		calendar.setTimeInMillis(millis);
		return calendar.get(Calendar.YEAR);
	}

	public static String formatDate(int runeday, Calendar calendar) {
		long millis = ((long) runeday + 11745L) * 86400000L;
		calendar.setTime(new Date(millis));
		int day = calendar.get(Calendar.DAY_OF_MONTH);
		int month = calendar.get(Calendar.MONTH);
		int year = calendar.get(Calendar.YEAR);
		return day + "-" + monthNames[month] + "-" + year;
	}

	public static boolean leapYear(int year) {
		if (year < 0) {
			return (year + 1) % 4 == 0;
		}
		if (year < 1582) {
			return year % 4 == 0;
		}
		if (year % 4 != 0) {
			return false;
		}
		if (year % 100 != 0) {
			return true;
		}
		return year % 400 == 0;
	}
}
