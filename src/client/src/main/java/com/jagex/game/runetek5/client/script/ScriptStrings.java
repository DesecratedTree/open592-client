package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.deob.Class154;

/** Custom string and character helpers. The interpreter keeps stack and pointers. */
public final class ScriptStrings {

	private ScriptStrings() {
	}

	public static String appendChar(String text, int value) {
		if (value == -1) {
			throw new RuntimeException("null char");
		}
		return text + (char) value;
	}

	public static int length(String text) {
		return text == null ? 0 : text.length();
	}

	public static boolean isPrintable(int value) {
		char c = (char) value;
		return c >= ' ' && c <= '~' || c >= '\u00a0' && c <= '\u00ff' || c == '\u20ac' || c == '\u0152' || c == '\u2014' || c == '\u0153' || c == '\u0178';
	}

	public static boolean isAlphanumeric(int value) {
		char c = (char) value;
		return c >= '0' && c <= '9' || c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z';
	}

	public static boolean isLetter(int value) {
		char c = (char) value;
		return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z';
	}

	public static boolean isDigit(int value) {
		char c = (char) value;
		return c >= '0' && c <= '9';
	}

	public static int toLowerCase(int value) {
		return Character.toLowerCase((char) value);
	}

	public static int toUpperCase(int value) {
		return Character.toUpperCase((char) value);
	}

	public static String concatInt(String text, int value) {
		return text + value;
	}

	public static String concat(String left, String right) {
		return left + right;
	}

	public static String appendSignedInt(String text, int value) {
		return text + Class154.method3691(value);
	}

	public static String lowercase(String text) {
		return text.toLowerCase();
	}

	public static String fromInt(int value) {
		return Integer.toString(value);
	}

	public static String choose(boolean condition, String whenTrue, String whenFalse) {
		return condition ? whenTrue : whenFalse;
	}

	public static String escapeTags(String text) {
		int length = text.length();
		int extra = 0;
		for (int i = 0; i < length; i++) {
			char c = text.charAt(i);
			if (c == '<' || c == '>') {
				extra += 3;
			}
		}
		StringBuffer result = new StringBuffer(extra + length);
		for (int i = 0; i < length; i++) {
			char c = text.charAt(i);
			if (c == '<') {
				result.append("<lt>");
			} else if (c == '>') {
				result.append("<gt>");
			} else {
				result.append(c);
			}
		}
		return result.toString();
	}

	public static String formatLong(boolean grouped, long value, int decimals, int language) {
		char decimalPoint = ',';
		char separator = '.';
		if (language == 0) {
			decimalPoint = '.';
			separator = ',';
		}
		if (language == 2) {
			separator = ' ';
		}
		boolean negative = false;
		if (value < 0L) {
			negative = true;
			value = -value;
		}
		StringBuffer result = new StringBuffer(26);
		if (decimals > 0) {
			for (int i = 0; i < decimals; i++) {
				int before = (int) value;
				value /= 10L;
				result.append((char) (before + 48 - (int) value * 10));
			}
			result.append(decimalPoint);
		}
		int digitCount = 0;
		while (true) {
			int before = (int) value;
			value /= 10L;
			result.append((char) (before + 48 - (int) value * 10));
			if (value == 0L) {
				if (negative) {
					result.append('-');
				}
				return result.reverse().toString();
			}
			if (grouped) {
				digitCount++;
				if (digitCount % 3 == 0) {
					result.append(separator);
				}
			}
		}
	}

	public static String stripTags(String text) {
		StringBuffer result = new StringBuffer(text.length());
		boolean insideTag = false;
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if (c == '<') {
				insideTag = true;
			} else if (c == '>') {
				insideTag = false;
			} else if (!insideTag) {
				result.append(c);
			}
		}
		return result.toString();
	}
}
