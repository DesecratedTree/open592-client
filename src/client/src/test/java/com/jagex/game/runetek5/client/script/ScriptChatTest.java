package com.jagex.game.runetek5.client.script;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScriptChatTest {

	@Test
	void stringAtReturnsEntryOrEmptyString() {
		String[] values = new String[100];
		values[0] = "first";
		values[99] = "last";
		assertEquals("first", ScriptChat.stringAt(values, 0));
		assertEquals("last", ScriptChat.stringAt(values, 99));
		assertEquals("", ScriptChat.stringAt(values, 50));
		assertEquals("", ScriptChat.stringAt(values, 100));
	}

	@Test
	void numberAtUsesFallbackPastTheTableLimit() {
		int[] values = new int[100];
		values[0] = 0;
		values[99] = 42;
		assertEquals(0, ScriptChat.numberAt(values, 0, -1));
		assertEquals(42, ScriptChat.numberAt(values, 99, -1));
		assertEquals(-1, ScriptChat.numberAt(values, 100, -1));
		assertEquals(7, ScriptChat.numberAt(values, 100, 7));
	}

	@Test
	void numberForLabelRequiresAnExistingLabel() {
		String[] labels = new String[100];
		int[] values = new int[100];
		labels[0] = "named";
		values[0] = 12;
		values[1] = 34;
		labels[99] = "zero";
		values[99] = 0;
		assertEquals(12, ScriptChat.numberForLabel(labels, values, 0, -1));
		assertEquals(-1, ScriptChat.numberForLabel(labels, values, 1, -1));
		assertEquals(0, ScriptChat.numberForLabel(labels, values, 99, -1));
		assertEquals(5, ScriptChat.numberForLabel(labels, values, 100, 5));
		assertEquals(0, ScriptChat.numberForLabel(labels, values, 100, 0));
	}

	@Test
	void truncateMessageReplacesNullAndCutsAtEightyCharacters() {
		assertEquals("", ScriptChat.truncateMessage(null));
		assertEquals("", ScriptChat.truncateMessage(""));
		String shortText = repeat('a', 79);
		assertEquals(shortText, ScriptChat.truncateMessage(shortText));
		String exactText = repeat('b', 80);
		assertEquals(exactText, ScriptChat.truncateMessage(exactText));
		String longText = repeat('c', 81);
		assertEquals(repeat('c', 80), ScriptChat.truncateMessage(longText));
		String muchLonger = repeat('x', 120) + "y";
		assertEquals(repeat('x', 80), ScriptChat.truncateMessage(muchLonger));
	}

	private static String repeat(char value, int count) {
		StringBuilder builder = new StringBuilder(count);
		for (int i = 0; i < count; i++) {
			builder.append(value);
		}
		return builder.toString();
	}
}
