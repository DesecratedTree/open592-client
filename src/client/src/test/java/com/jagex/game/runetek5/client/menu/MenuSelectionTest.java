package com.jagex.game.runetek5.client.menu;

import com.jagex.game.runetek5.deob.Class183;
import com.jagex.game.runetek5.sound.jagtheora.OggOtherStream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MenuSelectionTest {
	@Test
	void priorityIsStableOnBothSidesOf1000() {
		Class183 entries = new Class183();
		Class183 scratch = new Class183();
		for (int action : new int[]{999, 1000, 45, 2045}) {
			entries.method4137(new OggOtherStream("", "", 0, action, 0, 0L, 0, 0, false, false));
		}
		MenuSelection.orderEntries(entries, scratch);
		MenuSelection.orderEntries(entries, scratch);
		for (int action : new int[]{1000, 2045, 999, 45}) {
			assertEquals(action, ((OggOtherStream) entries.method4136()).anInt5699);
		}
		assertNull(entries.method4136());
		assertNull(scratch.method4136());
	}

	@Test
	void hoverIncludesTheBottomPixelEvenWhereStandardClicksLeaveAGap() {
		for (boolean alternate : new boolean[]{false, true}) {
			int baseline = 50 + (alternate ? 33 : 31);
			assertEquals(1, MenuSelection.hoverRowAt(11, baseline + 3, 10, 50, 30, 2, alternate));
			assertEquals(alternate ? 1 : -1, MenuSelection.rowAt(11, baseline + 3, 10, 50, 30, 2, alternate));
			assertEquals(0, MenuSelection.hoverRowAt(11, baseline + 4, 10, 50, 30, 2, alternate));
			assertEquals(-1, MenuSelection.hoverRowAt(40, baseline, 10, 50, 30, 2, alternate));
		}
	}

	@Test
	void rowEdgesAreExclusiveAndTopRowSelectsLastEntry() {
		for (boolean alternate : new boolean[]{false, true}) {
			int baseline = 50 + (alternate ? 33 : 31);
			int bottom = baseline + (alternate ? 4 : 3);
			assertEquals(-1, MenuSelection.rowAt(10, baseline, 10, 50, 30, 2, alternate));
			assertEquals(-1, MenuSelection.rowAt(40, baseline, 10, 50, 30, 2, alternate));
			assertEquals(-1, MenuSelection.rowAt(11, baseline - 13, 10, 50, 30, 2, alternate));
			assertEquals(1, MenuSelection.rowAt(11, baseline - 12, 10, 50, 30, 2, alternate));
			assertEquals(1, MenuSelection.rowAt(39, bottom - 1, 10, 50, 30, 2, alternate));
			assertEquals(alternate ? 0 : -1, MenuSelection.rowAt(11, bottom, 10, 50, 30, 2, alternate));
			assertEquals(0, MenuSelection.rowAt(11, baseline + 16, 10, 50, 30, 2, alternate));
		}
	}

	@Test
	void tenPixelMarginKeepsMenuOpen() {
		assertFalse(MenuSelection.outside(0, 10, 10, 20, 30, 40));
		assertFalse(MenuSelection.outside(50, 70, 10, 20, 30, 40));
		assertTrue(MenuSelection.outside(-1, 10, 10, 20, 30, 40));
		assertTrue(MenuSelection.outside(50, 71, 10, 20, 30, 40));
	}
}
