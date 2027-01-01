package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HdWaterTest {
	@Test
	void worldSnapshotExcludesHudAndCapsAllocation() {
		assertTrue(HdWaterScene.fits(10, 20, 790, 580, 800, 600));
		assertFalse(HdWaterScene.fits(11, 20, 790, 580, 800, 600));
		assertFalse(HdWaterScene.fits(10, 21, 790, 580, 800, 600));
		assertFalse(HdWaterScene.fits(-1, 0, 790, 580, 800, 600));
		assertFalse(HdWaterScene.fits(0, 0, 0, 580, 800, 600));
		assertTrue(HdWaterScene.fits(0, 0, 3840, 2160, 3840, 2160));
		assertFalse(HdWaterScene.fits(0, 0, 4096, 4096, 4096, 4096));
	}

	@ParameterizedTest
	@CsvSource({"0,false", "2,false", "3,false", "4,true", "5,false", "7,false", "8,true", "9,true"})
	void surfaceEffectsRequireDepthAndAboveWaterView(int effect, boolean eligible) {
		assertEquals(eligible, HdWater.eligible(-1, effect, false, 3));
		assertFalse(HdWater.eligible(-1, effect, true, 3));
		assertFalse(HdWater.eligible(-1, effect, false, 2));
	}

	@Test
	void flatWaterNeedsRecordedMaterialAndSurface() {
		for (int id : new int[]{1, 137, 174}) {
			assertTrue(HdWater.eligible(id, 2, false, 2));
			assertTrue(HdWater.flat(id, 2, 3));
			assertFalse(HdWater.eligible(id, 2, true, 2));
			assertFalse(HdWater.eligible(id, 2, false, 1));
		}
		for (int id : new int[]{669, 651, 671}) {
			assertTrue(HdWater.eligible(id, 4, false, 2));
			assertFalse(HdWater.flat(id, 4, 3));
		}
		assertFalse(HdWater.eligible(670, 4, false, 2));
		assertFalse(HdWater.eligible(276, 2, false, 3));
	}

	@Test
	void flatWaterUsesRecordedNativeTileAverages() {
		assertEquals(0x579780, HdWater.flatTint(137));
		assertEquals(0x579780, HdWater.flatTint(651));
		assertEquals(0x92bac1, HdWater.flatTint(174));
		assertEquals(0x92bac1, HdWater.flatTint(671));
		assertEquals(0x7f94b2, HdWater.flatTint(1));
		assertEquals(0x7f94b2, HdWater.flatTint(-1));
	}

	@ParameterizedTest
	@CsvSource({"2", "28", "24", "21", "50"})
	void wavePhaseDependsOnElapsedTimeAndWraps(int seconds) {
		long period = seconds * 1000L;
		assertEquals(0.0F, HdWater.phase(0, seconds));
		assertEquals((float) Math.PI, HdWater.phase(period / 2, seconds), 0.00001F);
		assertEquals(HdWater.phase(20, seconds), HdWater.phase(period + 20, seconds));
		assertEquals(HdWater.phase(-1, seconds), HdWater.phase(period - 1, seconds));
		assertEquals(HdWater.phase(1000, seconds), HdWater.phase(4_200_001_000L, seconds));
	}
}
