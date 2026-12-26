package com.jagex.game.runetek5.client.runelite;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import net.runelite.api.MenuAction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** A 592 menu opcode maps by its number; anything unnamed maps to nothing. */
class MenuActionMappingTest {

	@Test
	@DisplayName("named 592 menu opcodes map to their action")
	void namedOpcodes_shouldMap() {
		assertAll(
			() -> assertEquals(MenuAction.GAME_OBJECT_FIRST_OPTION, MenuActionMapping.fromDeobOpcode(3)),
			() -> assertEquals(MenuAction.GAME_OBJECT_SECOND_OPTION, MenuActionMapping.fromDeobOpcode(4)),
			() -> assertEquals(MenuAction.PLAYER_FIRST_OPTION, MenuActionMapping.fromDeobOpcode(44)),
			() -> assertEquals(MenuAction.CC_OP, MenuActionMapping.fromDeobOpcode(57)),
			() -> assertEquals(MenuAction.SPELL_CAST_ON_WIDGET, MenuActionMapping.fromDeobOpcode(58)),
			() -> assertEquals(MenuAction.GAME_OBJECT_FIFTH_OPTION, MenuActionMapping.fromDeobOpcode(1001)),
			() -> assertEquals(MenuAction.EXAMINE_ITEM, MenuActionMapping.fromDeobOpcode(1005))
		);
	}

	@Test
	@DisplayName("the deprioritise offset is normalised before the lookup")
	void deprioritisedOpcode_shouldMap() {
		assertAll(
			() -> assertEquals(MenuAction.GAME_OBJECT_FIRST_OPTION, MenuActionMapping.fromDeobOpcode(3 + 2000)),
			() -> assertEquals(3, MenuActionMapping.normalise(3 + 2000)),
			() -> assertEquals(3, MenuActionMapping.normalise(3))
		);
	}

	@Test
	@DisplayName("an opcode this revision does not name maps to nothing")
	void unnamedOpcode_shouldMapToNull() {
		assertAll(
			() -> assertNull(MenuActionMapping.fromDeobOpcode(9999)),
			() -> assertNull(MenuActionMapping.fromDeobOpcode(-1))
		);
	}
}
