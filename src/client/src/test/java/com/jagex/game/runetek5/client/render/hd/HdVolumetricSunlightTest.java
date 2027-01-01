package com.jagex.game.runetek5.client.render.hd;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HdVolumetricSunlightTest {
	private static HdSettings settings(boolean enabled, boolean shadows, int sun, int strength, int ao) {
		return new HdSettings(enabled, true, true, false, shadows, sun, 100,
				false, false, false, false, null, null, 100, ao, strength);
	}

	@Test
	void outdoorSunlightRequiresEnabledShadowsAndSun() {
		for (int mask = 0; mask < 16; mask++) {
			HdSettings options = settings((mask & 1) != 0, (mask & 2) != 0, mask & 4, mask & 8, 0);
			assertEquals(mask == 15, options.postProcessing());
			assertEquals(mask == 15, HdVolumetricSunlight.enabled(options, HdEnvironment.Kind.OUTDOOR));
			assertFalse(HdVolumetricSunlight.enabled(options, HdEnvironment.Kind.INTERIOR));
			assertFalse(HdVolumetricSunlight.enabled(options, HdEnvironment.Kind.UNDERWATER));
			assertFalse(options.postProcessing(false));
		}
		assertTrue(settings(true, false, 100, 50, 20).postProcessing(false));
	}

	@Test
	void presetsAndStrengthAreBoundedAndOldProfilesOptOut() {
		HdSettings legacy = new HdSettings(true, true, true, false, true, 100, 100);
		assertEquals(legacy, settings(true, true, 100, -1, 0));
		assertNotEquals(legacy, settings(true, true, 100, 1, 0));
		assertEquals(100, settings(true, true, 100, 101, 0).volumetricSunlight);
		assertEquals(6, HdVolumetricSunlight.samples(HdSettings.Quality.PERFORMANCE));
		assertEquals(10, HdVolumetricSunlight.samples(HdSettings.Quality.BALANCED));
		assertEquals(16, HdVolumetricSunlight.samples(HdSettings.Quality.HIGH));
	}

	@Test
	void cameraRayMatchesDirectWorldProjectionAfterRotationAndTranslation() {
		float[] camera = HdShadowMap.identity();
		camera[0] = camera[10] = 0;
		camera[2] = -1;
		camera[8] = 1;
		camera[12] = -234;
		camera[13] = 55;
		camera[14] = 107;
		HdShadowMap.ShadowView view = HdShadowMap.forScene(new float[] {1, 2, 3}, camera, 3064, 3128);
		float[] row = new float[4];
		float x = view.getRightX(), y = view.getRightY(), z = view.getRightZ();
		HdVolumetricSunlight.project(row, 0, camera, view, x, y, z, view.getExtentX());
		// Camera maps (a,b,c) to (c - 234, b + 55, 107 - a).
		for (int a : new int[] {-500, 0, 107}) {
			float expected = 0.5f + ((a - view.getCentreX()) * x + (100 - view.getCentreY()) * y
					+ (800 - view.getCentreZ()) * z) / (2 * view.getExtentX());
			assertEquals(expected, 566 * row[0] + 155 * row[1] + (107 - a) * row[2] + row[3], 0.000001f);
		}
	}
}
