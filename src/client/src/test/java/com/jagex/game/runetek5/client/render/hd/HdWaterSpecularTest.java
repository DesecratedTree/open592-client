package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HdWaterSpecularTest {
	private static final HdEnvironment OUTDOOR = HdEnvironment.DEFAULT;
	private static final HdEnvironment INTERIOR = HdEnvironment.select(3064, 3128, 0, false, 0F, null);
	private static final HdEnvironment UNDERWATER = HdEnvironment.select(3064, 3128, 0, true, 0.8F,
			new float[] {1F, 2F, 3F});

	private static HdSettings options(boolean enabled, boolean water, boolean waterSpecular, int sunStrength,
			HdSettings.Sky sky) {
		return new HdSettings(enabled, true, false, water, false, sunStrength, 100,
				false, false, false, false, null, null, 100, 0, 0, sky, -1, 0, 0, 0, 0, 0, waterSpecular);
	}

	@Test
	void gatingRequiresOutdoorWaterAndEnabledReflections() {
		HdSettings on = options(true, true, true, 100, HdSettings.Sky.CLEAR);
		HdWaterSpecular selected = HdWaterSpecular.select(on, OUTDOOR, false, true);
		assertNotSame(HdWaterSpecular.NONE, selected);
		assertSame(HdWaterSpecular.NONE, HdWaterSpecular.select(null, OUTDOOR, false, true));
		assertSame(HdWaterSpecular.NONE, HdWaterSpecular.select(on, null, false, true));
		assertSame(HdWaterSpecular.NONE, HdWaterSpecular.select(options(false, true, true, 100, HdSettings.Sky.CLEAR),
				OUTDOOR, false, true));
		assertSame(HdWaterSpecular.NONE, HdWaterSpecular.select(options(true, false, true, 100, HdSettings.Sky.CLEAR),
				OUTDOOR, false, true));
		assertSame(HdWaterSpecular.NONE, HdWaterSpecular.select(options(true, true, false, 100, HdSettings.Sky.CLEAR),
				OUTDOOR, false, true));
		assertSame(HdWaterSpecular.NONE, HdWaterSpecular.select(options(true, true, true, 0, HdSettings.Sky.CLEAR),
				OUTDOOR, false, true));
		assertEquals(HdEnvironment.Kind.INTERIOR, INTERIOR.getKind());
		assertEquals(HdEnvironment.Kind.UNDERWATER, UNDERWATER.getKind());
		for (HdEnvironment blocked : new HdEnvironment[] {INTERIOR, UNDERWATER}) {
			assertSame(HdWaterSpecular.NONE, HdWaterSpecular.select(on, blocked, false, true));
		}
	}

	@Test
	void sunModeWorksForDaylightSkiesAndKeepsSunStrengthBounded() {
		for (HdSettings.Sky sky : new HdSettings.Sky[] {HdSettings.Sky.NATIVE, HdSettings.Sky.CLEAR,
				HdSettings.Sky.CLOUDY, HdSettings.Sky.SUNSET}) {
			HdSettings settings = options(true, true, true, 140, sky);
			HdWaterSpecular state = HdWaterSpecular.select(settings, OUTDOOR, false, true);
			assertEquals(HdWaterSpecular.SUN_STRENGTH, state.sun);
			assertEquals(0F, state.moon);
			assertEquals(1F, state.sun);
			HdWaterSpecular customSkybox = HdWaterSpecular.select(settings, OUTDOOR, true, true);
			assertEquals(state.sun, customSkybox.sun);
			assertEquals(state.moon, customSkybox.moon);
		}
		HdSettings lowSun = options(true, true, true, 1, HdSettings.Sky.CLEAR);
		assertEquals(1F, HdWaterSpecular.select(lowSun, OUTDOOR, false, true).sun);
	}

	@Test
	void moonModeNeedsTheCustomSkyAndIsBoosted() {
		HdSettings moon = options(true, true, true, 100, HdSettings.Sky.MOONLIGHT);
		HdWaterSpecular state = HdWaterSpecular.select(moon, OUTDOOR, false, true);
		assertEquals(0F, state.sun);
		assertEquals(HdWaterSpecular.MOON_STRENGTH, state.moon);
		assertTrue(state.moon > state.sun);
		assertTrue(state.moon > 1F);
		assertSame(HdWaterSpecular.NONE, HdWaterSpecular.select(moon, OUTDOOR, false, false));
		assertSame(HdWaterSpecular.NONE, HdWaterSpecular.select(moon, OUTDOOR, true, true));
		assertSame(HdWaterSpecular.NONE, HdWaterSpecular.select(moon, INTERIOR, false, true));
	}

	@Test
	void noneStateIsZeroAndOldSettingsKeepReflectionsOff() {
		assertEquals(0F, HdWaterSpecular.NONE.sun);
		assertEquals(0F, HdWaterSpecular.NONE.moon);
		HdSettings old = new HdSettings(true, false, false, true, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, HdSettings.Sky.CLEAR, -1, 0, 0, 0, 0, 0);
		assertSame(HdWaterSpecular.NONE, HdWaterSpecular.select(old, OUTDOOR, false, true));
	}
}
