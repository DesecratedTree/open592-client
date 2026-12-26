package com.jagex.game.runetek5.client.script;

/** Pure chat lookup helpers for opcodes 5003–5019. */
public final class ScriptChat {

	private static final int MAX_CHAT_ENTRIES = 100;

	private ScriptChat() {
	}

	public static String stringAt(String[] values, int index) {
		String value = index < MAX_CHAT_ENTRIES ? values[index] : null;
		return value == null ? "" : value;
	}

	public static int numberAt(int[] values, int index, int fallback) {
		return index < MAX_CHAT_ENTRIES ? values[index] : fallback;
	}

	public static int numberForLabel(String[] labels, int[] values, int index, int fallback) {
		return index < MAX_CHAT_ENTRIES && labels[index] != null ? values[index] : fallback;
	}

	public static String truncateMessage(String text) {
		if (text == null) {
			return "";
		}
		return text.length() > 80 ? text.substring(0, 80) : text;
	}
}
