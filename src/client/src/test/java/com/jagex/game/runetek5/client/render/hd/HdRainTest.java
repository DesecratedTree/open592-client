package com.jagex.game.runetek5.client.render.hd;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HdRainTest {
	private static HdSettings options(boolean enabled, int rain) {
		return new HdSettings(enabled, false, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, rain);
	}

	@Test
	void rainIsOptionalAndDoesNotRequirePostProcessingOrWater() {
		HdCapabilities shaders = new HdCapabilities(2, 1, true, true, true, false, false, false, false);
		HdSettings old = new HdSettings(true, false, false, false, false, 100, 100);
		assertEquals(old, options(true, -4));
		assertNotEquals(old, options(true, 1));
		assertEquals(100, options(true, 150).rain);
		assertEquals(HdPlan.NONE, HdPlan.plan(options(true, 0), shaders));
		assertEquals(HdPlan.NONE, HdPlan.plan(options(false, 100), shaders));
		assertEquals(HdPlan.NONE, HdPlan.plan(options(true, 100), HdCapabilities.NONE));
		HdPlan plan = HdPlan.plan(options(true, 50), shaders);
		assertTrue(plan.isRain());
		assertTrue(plan.isAnyEnabled());
		assertFalse(plan.postProcessing());
		assertEquals("rain", plan.describe());
		assertEquals(plan, plan.withoutSky().withoutShadows().withoutWater().withoutPost());
		assertEquals(HdPlan.NONE, plan.withoutRain());
	}

	@Test
	void travelWrapsEvenAfterLongSessions() {
		for (int period : new int[] {2560, 32000, 64000}) {
			assertEquals(0f, HdRain.phase(0, period));
			assertEquals(0.5f, HdRain.phase(period / 2, period));
			assertEquals(0f, HdRain.phase(period, period));
			assertEquals(HdRain.phase(period - 1, period), HdRain.phase(-1, period));
			assertEquals(HdRain.phase(73, period), HdRain.phase(100000000L * period + 73, period));
		}
	}

	@Test
	void cameraAndBaseRebaseCancelAcrossNegativeCoordinates() {
		for (int base : new int[] {-8, 0, 3064, 3128}) {
			for (float travel : new float[] {-4000, 0, 500}) {
				float before = HdRain.relative(6410, base, travel);
				assertTrue(before >= 0 && before < HdRain.PERIOD);
				assertEquals(before, HdRain.relative(6410 - 8 * 128, base + 8, travel));
				assertEquals(before, HdRain.relative(6410, base, travel + HdRain.PERIOD));
			}
		}
	}
}
