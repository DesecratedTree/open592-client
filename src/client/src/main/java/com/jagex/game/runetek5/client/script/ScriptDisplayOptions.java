package com.jagex.game.runetek5.client.script;

/** Pure value helpers for display option opcodes 6000–6035. */
public final class ScriptDisplayOptions {

	private ScriptDisplayOptions() {
	}

	public static int clamp(int value, int min, int max) {
		if (value < min) {
			return min;
		}
		if (value > max) {
			return max;
		}
		return value;
	}

	public static int inRangeOrDefault(int value, int min, int max, int fallback) {
		return value < min || value > max ? fallback : value;
	}

	public static boolean isTrue(int value) {
		return value == 1;
	}

	public static boolean isNonZero(int value) {
		return value != 0;
	}
}
