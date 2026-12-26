package com.jagex.game.runetek5.client.runelite;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.sound.jagtheora.OggOtherStream;
import net.runelite.api.MenuEntry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The mouse-over tooltip reads {@code client.getMenuEntries()} once per client
 * tick, so the array has to be the client's own mini menu in RuneLite's order:
 * higher indices are toward the top of the menu, and the entry under the cursor
 * is the last one.
 *
 * <p>592 appends each new entry directly after the deque's sentinel and draws it
 * at the top, so reading the deque backwards already is that order. These tests
 * pin both halves of that: the fields a plugin sees, and which end of the array
 * is the hovered entry.
 */
class DeobMenuEntriesTest {

	private DeobGameClient client;

	@BeforeEach
	void setUp() {
		Class126.aClass183_28.method4138();
		client = new DeobGameClient();
	}

	@AfterEach
	void tearDown() {
		// The deque is the client's own menu; never leave test entries in it.
		Class126.aClass183_28.method4138();
	}

	@Test
	@DisplayName("no menu is an empty array, never null")
	void getMenuEntries_shouldBeEmptyWithoutAMenu() {
		assertNotNull(client.getMenuEntries(), "plugins iterate the array without a null check");
		assertEquals(0, client.getMenuEntries().length);
	}

	@Test
	@DisplayName("the array is the client menu, oldest first, with the hovered entry last")
	void getMenuEntries_shouldMirrorTheClientMenuInDisplayOrder() {
		Class126.aClass183_28.method4137(entry("Walk here", "", 0, -1, 0, 0));
		Class126.aClass183_28.method4137(entry("Examine", "Guard", 1003, 50, 3200, 3201));
		Class126.aClass183_28.method4137(entry("Attack", "Guard", 44, 50, 3200, 3201));

		MenuEntry[] entries = client.getMenuEntries();

		assertAll(
			() -> assertEquals(3, entries.length),
			() -> assertEquals("Walk here", entries[0].getOption(), "the oldest entry is at the bottom"),
			() -> assertEquals("Examine", entries[1].getOption()),
			() -> assertEquals("Attack", entries[2].getOption(), "the newest entry is the one under the cursor"),
			() -> assertEquals("Guard", entries[2].getTarget()),
			() -> assertEquals(44, entries[2].getType()),
			() -> assertEquals(50, entries[2].getIdentifier()),
			() -> assertEquals(3200, entries[2].getParam0()),
			() -> assertEquals(3201, entries[2].getParam1())
		);
	}

	@Test
	@DisplayName("clearing the client menu empties the array the tooltip reads")
	void getMenuEntries_shouldFollowTheClientMenuBeingCleared() {
		Class126.aClass183_28.method4137(entry("Attack", "Guard", 44, 50, 3200, 3201));
		assertEquals(1, client.getMenuEntries().length);

		Class126.aClass183_28.method4138();

		assertEquals(0, client.getMenuEntries().length);
	}

	/** One 592 menu entry: option, target, opcode, identifier, param0, param1. */
	private static OggOtherStream entry(String option, String target, int opcode, int identifier, int param0, int param1) {
		return new OggOtherStream(option, target, 0, opcode, -1, identifier, param0, param1, false, false);
	}
}
