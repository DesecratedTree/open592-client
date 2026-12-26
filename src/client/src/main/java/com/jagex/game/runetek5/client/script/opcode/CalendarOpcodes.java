package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.core.time.Class168;
import com.jagex.game.runetek5.client.script.ScriptCalendar;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class CalendarOpcodes {
	private CalendarOpcodes() {
	}

	static void execute(int opcode) {
		int dayOrYear;
		int year;
		int month;
		if (opcode == 6300) {
			intStack[intStackPtr++] = ScriptCalendar.minutes(Class168.now());
			return;
		}
		if (opcode == 6301) {
			intStack[intStackPtr++] = ScriptCalendar.runeDay(Class168.now());
			return;
		}
		if (opcode == 6302) {
			intStackPtr -= 3;
			dayOrYear = intStack[intStackPtr];
			month = intStack[intStackPtr + 1];
			year = intStack[intStackPtr + 2];
			intStack[intStackPtr++] = ScriptCalendar.dateToRuneDay(LOCAL_CALENDAR, year, month, dayOrYear);
			return;
		}
		if (opcode == 6303) {
			intStack[intStackPtr++] = ScriptCalendar.year(Class168.now(), LOCAL_CALENDAR);
			return;
		}
		if (opcode == 6304) {
			dayOrYear = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptCalendar.leapYear(dayOrYear) ? 1 : 0;
			return;
		}
		throw new IllegalStateException();
	}
}
