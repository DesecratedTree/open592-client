package com.jagex.game.runetek5.client.menu;

import com.jagex.game.runetek5.Skybox;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub22;
import com.jagex.game.runetek5.sound.jagtheora.OggOtherStream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MenuBuilderTest {
	@Test
	void numberedNpcActionsKeepEmptySlots() {
		assertArrayEquals(new String[]{"0: ", "1: ", "2: ", "3: ", "4: "}, MenuBuilder.numberedActions(null));
		assertArrayEquals(new String[]{"0: Talk", "1: ", "2: ", "3: ", "4: Trade"},
				MenuBuilder.numberedActions(new String[]{"Talk", null, null, null, "Trade"}));
	}


	@Test
	void appendsUntilTheLegacyLimitAndBlocksWhileScrolling() {
		assertTrue(MenuBuilder.canAppend(0, false));
		assertTrue(MenuBuilder.canAppend(499, false));
		assertFalse(MenuBuilder.canAppend(500, false));
		assertFalse(MenuBuilder.canAppend(0, true));
	}

	@Test
	void appendKeepsQueueOrderAndResetClearsIt() {
		int savedSize = Skybox.anInt6710;
		boolean savedScroll = Class4_Sub6_Sub22.aBoolean411;
		try {
			MenuBuilder.reset();
			MenuBuilder.append(1, true, 10L, 2, "Target A", false, "Option A", 3, 4, -1);
			MenuBuilder.append(5, false, 11L, 6, "Target B", true, "Option B", 7, 8, 9);
			assertEquals(2, Skybox.anInt6710);
			OggOtherStream first = (OggOtherStream) Class126.aClass183_28.method4140();
			OggOtherStream second = (OggOtherStream) Class126.aClass183_28.method4144();
			assertEquals("Option A", first.aString55);
			assertEquals("Target A", first.aString56);
			assertEquals("Option B", second.aString55);
			assertEquals("Target B", second.aString56);
			MenuBuilder.reset();
			assertEquals(0, Skybox.anInt6710);
			assertNull(Class126.aClass183_28.method4140());
		} finally {
			MenuBuilder.reset();
			Skybox.anInt6710 = savedSize;
			Class4_Sub6_Sub22.aBoolean411 = savedScroll;
		}
	}
}
