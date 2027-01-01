package com.jagex.game.runetek5.client.render.hd;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HdSkyTest {
	private static HdSettings settings(boolean enabled, HdSettings.Sky sky) {
		return new HdSettings(enabled, false, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, sky);
	}

	@Test
	void nativeProfilesAreUnchangedAndSkyNeedsOnlyShaders() {
		HdSettings old = new HdSettings(true, false, false, false, false, 100, 100);
		assertEquals(old, settings(true, null));
		assertEquals(old, settings(true, HdSettings.Sky.NATIVE));
		HdCapabilities shaders = new HdCapabilities(2, 1, true, true, true, false, false, false, false);
		assertEquals(HdPlan.NONE, HdPlan.plan(old, shaders));
		assertNotEquals(settings(true, HdSettings.Sky.CLEAR), settings(true, HdSettings.Sky.CLOUDY));
		for (HdSettings.Sky sky : new HdSettings.Sky[] {HdSettings.Sky.CLEAR, HdSettings.Sky.CLOUDY}) {
			HdSettings options = settings(true, sky);
			assertEquals(HdPlan.NONE, HdPlan.plan(options, HdCapabilities.NONE));
			assertEquals(HdPlan.NONE, HdPlan.plan(settings(false, sky), shaders));
			HdPlan plan = HdPlan.plan(options, shaders);
			assertTrue(plan.isSky());
			assertTrue(plan.isAnyEnabled());
			assertFalse(plan.postProcessing());
			assertEquals("sky", plan.describe());
			assertEquals(plan, plan.withoutPost().withoutShadows().withoutWater());
			assertEquals(HdPlan.NONE, plan.withoutSky());
		}
	}

	@Test
	void customSkyboxesAndNonOutdoorScenesKeepTheNativeBackground() {
		for (HdSettings.Sky sky : HdSettings.Sky.values()) {
			for (HdEnvironment.Kind kind : HdEnvironment.Kind.values()) {
				assertFalse(HdSky.eligible(sky, kind, true));
				assertEquals(kind == HdEnvironment.Kind.OUTDOOR && sky != HdSettings.Sky.NATIVE,
						HdSky.eligible(sky, kind, false));
			}
		}
	}

	@Test
	void driftWrapsAtTheCloudLatticePeriod() {
		assertEquals(0f, HdSky.drift(0));
		assertEquals(1f, HdSky.drift(50000));
		assertEquals(32f, HdSky.drift(1599999), 0.00003f);
		assertEquals(0f, HdSky.drift(1600000));
		assertEquals(HdSky.drift(1599999), HdSky.drift(-1));
		assertEquals(HdSky.drift(12345), HdSky.drift(1600000012345L));
	}
}
