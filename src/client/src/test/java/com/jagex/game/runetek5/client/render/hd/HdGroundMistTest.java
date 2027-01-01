package com.jagex.game.runetek5.client.render.hd;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HdGroundMistTest {
	private static HdSettings options(boolean enabled, int rgb, int strength) {
		return new HdSettings(enabled, false, false, false, false, 100, 100, false, false, false, false,
				null, null, 100, 0, 0, null, rgb, strength);
	}

	@Test
	void independentFogAndMistGates() {
		HdCapabilities full = new HdCapabilities(3, 0, true, true, true, true, true, true, true);
		for (int mask = 0; mask < 8; mask++) {
			boolean enabled = (mask & 1) != 0, fog = (mask & 2) != 0, mist = (mask & 4) != 0;
			HdSettings options = options(enabled, fog ? 0xCBCDEF : -1, mist ? 60 : 0);
			HdPlan plan = HdPlan.plan(options, full);
			assertEquals(enabled && (fog || mist), plan.isAnyEnabled());
			assertEquals(enabled && mist, plan.postProcessing());
			assertEquals(enabled && fog, plan.withoutPost().isAnyEnabled());
			assertEquals(enabled && fog, plan.describe().contains("fog"));
		}
	}

	@Test
	void controlsClampAndLegacySettingsKeepNativeColors() {
		HdSettings old = new HdSettings(true, false, false, false, false, 100, 100);
		assertEquals(old, options(true, -1, -1));
		assertNotEquals(old, options(true, 0, 0));
		assertNotEquals(old, options(true, -1, 1));
		assertEquals(100, options(true, 0xffffff, 105).groundMist);
		assertEquals(options(true, 0, 100).hashCode(), options(true, 0, 101).hashCode());
	}

	@Test
	void groundReferenceUsesInverseCameraTranslationEvenAtSteepPitch() {
		float[] view = HdShadowMap.identity();
		view[5] = view[10] = 0;
		view[6] = 1;
		view[9] = -1;
		view[12] = -1200;
		view[13] = 1500;
		view[14] = 350;
		assertEquals(1200, HdGroundMist.cameraCoordinate(view, 0));
		assertEquals(-350, HdGroundMist.cameraCoordinate(view, 4));
		assertEquals(1500, HdGroundMist.cameraCoordinate(view, 8));
	}
}
