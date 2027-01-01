package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class HdSkyLightingTest {
	@Test
	void appliesOnlyToOutdoorPresetSkies() {
		for (HdSettings.Sky sky : HdSettings.Sky.values()) {
			for (HdEnvironment.Kind kind : HdEnvironment.Kind.values()) {
				assertNull(HdSkyLighting.select(sky, kind, true));
				boolean preset = sky == HdSettings.Sky.SUNSET || sky == HdSettings.Sky.MOONLIGHT;
				assertEquals(preset && kind == HdEnvironment.Kind.OUTDOOR,
						HdSkyLighting.select(sky, kind, false) != null);
			}
		}
	}

	@Test
	void changesDirectionAndTintButKeepsRegionAndNativeStrength() {
		HdEnvironment env = HdEnvironment.select(3064, 3128, 1, false, 0.6f, new float[]{1,2,3});
		assertSame(env, env.withLighting(null));
		for (HdSkyLighting preset : HdSkyLighting.values()) {
			HdEnvironment lit = env.withLighting(preset);
			assertEquals(3064, lit.getRegionX());
			assertEquals(3128, lit.getRegionY());
			assertEquals(1, lit.getPlane());
			assertEquals(env.getEffectiveSunScale(), lit.getEffectiveSunScale());
			assertEquals(env.getEffectiveAmbientScale(), lit.getEffectiveAmbientScale());
			assertEquals(1f, lit.getSunX() * lit.getSunX() + lit.getSunY() * lit.getSunY()
					+ lit.getSunZ() * lit.getSunZ(), 0.00001f);
			assertTrue(lit.getSunY() > 0);
			assertEquals(preset.horizon, preset.fog(HdSettings.NATIVE_FOG));
			assertEquals(0x123456, preset.fog(0x123456));
		}
		HdEnvironment dusk = env.withLighting(HdSkyLighting.SUNSET);
		HdEnvironment night = env.withLighting(HdSkyLighting.MOONLIGHT);
		assertTrue(dusk.getSunTintR() > dusk.getSunTintB());
		assertTrue(night.getAmbientTintB() > night.getAmbientTintR());
		assertTrue(night.getSunTintR() < dusk.getSunTintR());
	}

	@Test
	void unchangedInInteriorsAndUnderwater() {
		for (boolean underwater : new boolean[]{true, false}) {
			HdEnvironment env = HdEnvironment.select(0, 0, 0, underwater, 0, null);
			assertSame(env, env.withLighting(HdSkyLighting.MOONLIGHT));
		}
	}
}
