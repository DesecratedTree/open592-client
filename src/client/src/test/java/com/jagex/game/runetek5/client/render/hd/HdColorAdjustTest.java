package com.jagex.game.runetek5.client.render.hd;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HdColorAdjustTest {
	private static HdSettings settings(boolean enabled, int brightness, int saturation, int contrast) {
		return new HdSettings(enabled, false, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false,
				null, null, 0, brightness, saturation, contrast);
	}

	@Test
	void neutralByDefaultAndGatedWithPostProcessing() {
		HdSettings defaults = new HdSettings(true, false, false, false, false, 100, 100);
		assertEquals(100, defaults.brightness);
		assertEquals(100, defaults.saturation);
		assertEquals(100, defaults.contrast);
		assertFalse(defaults.postProcessing());
		assertFalse(HdColorAdjust.active(defaults));
		assertTrue(settings(true, 101, 100, 100).postProcessing());
		assertTrue(settings(true, 100, 99, 100).postProcessing());
		assertTrue(settings(true, 100, 100, 101).postProcessing());
		assertTrue(HdColorAdjust.active(settings(true, 101, 100, 100)));
		assertTrue(HdColorAdjust.active(settings(true, 100, 99, 100)));
		assertTrue(HdColorAdjust.active(settings(true, 100, 100, 101)));
		assertFalse(settings(false, 150, 150, 150).postProcessing());
		assertFalse(HdColorAdjust.active(null));
	}

	@Test
	void clampsBrightnessSaturationAndContrast() {
		HdSettings base = settings(true, 150, 80, 120);
		assertEquals(150, base.brightness);
		assertEquals(80, base.saturation);
		assertEquals(120, base.contrast);
		assertEquals(25, settings(true, -5, 100, 100).brightness);
		assertEquals(400, settings(true, 900, 100, 100).brightness);
		assertEquals(0, settings(true, 100, -5, 100).saturation);
		assertEquals(200, settings(true, 100, 250, 100).saturation);
		assertEquals(0, settings(true, 100, 100, -5).contrast);
		assertEquals(200, settings(true, 100, 100, 250).contrast);
		assertNotEquals(base, settings(true, 151, 80, 120));
		assertNotEquals(base, settings(true, 150, 81, 120));
		assertNotEquals(base, settings(true, 150, 80, 121));
		HdSettings same = settings(true, 150, 80, 120);
		assertEquals(base, same);
		assertEquals(base.hashCode(), same.hashCode());
		assertTrue(base.toString().contains("brightness=150"));
		assertTrue(base.toString().contains("saturation=80"));
		assertTrue(base.toString().contains("contrast=120"));
	}

	@Test
	void helperScalesAndGammaMatchUpstream() {
		assertEquals(1F, HdColorAdjust.saturation(100), 0.0001F);
		assertEquals(0F, HdColorAdjust.saturation(0), 0.0001F);
		assertEquals(2F, HdColorAdjust.saturation(200), 0.0001F);
		assertEquals(2F, HdColorAdjust.saturation(300), 0.0001F);
		assertEquals(1F, HdColorAdjust.contrast(100), 0.0001F);
		assertEquals(0.5F, HdColorAdjust.contrast(50), 0.0001F);
		assertEquals(1.5F, HdColorAdjust.contrast(150), 0.0001F);
		assertEquals(1F, HdColorAdjust.gamma(100), 0.0001F);
		assertEquals(0.5F, HdColorAdjust.gamma(200), 0.0001F);
		assertEquals(0.25F, HdColorAdjust.gamma(400), 0.0001F);
		assertEquals(4F, HdColorAdjust.gamma(25), 0.0001F);
		assertEquals(0.25F, HdColorAdjust.gamma(1000), 0.0001F);
		assertEquals(4F, HdColorAdjust.gamma(10), 0.0001F);
		assertEquals(25, HdColorAdjust.clampBrightness(0));
		assertEquals(400, HdColorAdjust.clampBrightness(1000));
		assertEquals(0, HdColorAdjust.clampSaturation(-1));
		assertEquals(200, HdColorAdjust.clampContrast(201));
	}

	@Test
	void colorAdjustmentsRunThroughThePostPassOnly() {
		HdCapabilities full = new HdCapabilities(3, 0, true, true, true, true, true, true, true);
		HdCapabilities legacy = new HdCapabilities(2, 1, true, true, true, true, true, true, true);
		HdSettings on = settings(true, 100, 100, 150);
		HdPlan plan = HdPlan.plan(on, full);
		assertTrue(plan.isAnyEnabled());
		assertTrue(plan.postProcessing());
		assertEquals("post", plan.describe());
		assertFalse(plan.withoutPost().isAnyEnabled());
		assertEquals(HdPlan.NONE, HdPlan.plan(on, legacy));
		assertEquals(HdPlan.NONE, HdPlan.plan(on, HdCapabilities.NONE));
		assertEquals(HdPlan.NONE, HdPlan.plan(settings(false, 150, 150, 150), full));
	}
}
