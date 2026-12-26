package com.jagex.game.runetek5.client.script;

/** Pure clamp helpers for the viewport option opcodes 6200–6202. */
public final class ScriptViewport {

	private ScriptViewport() {
	}

	public static int positiveOrDefault(int value, int fallback) {
		short clamped = (short) value;
		return clamped <= 0 ? fallback : clamped;
	}

	public static int orderedOrMax(int value, int minimum) {
		short clamped = (short) value;
		if (clamped <= 0) {
			return 32767;
		}
		return clamped < minimum ? minimum : clamped;
	}
}
