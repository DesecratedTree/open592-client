package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HdCausticsTest {
	private static HdSettings options(boolean enabled, boolean water, int sun, int value) {
		return new HdSettings(enabled, false, false, water, false, sun, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, value);
	}

	@Test
	void defaultPreservesExistingSettings() {
		HdSettings old = new HdSettings(true, false, false, true, false, 100, 100);
		assertEquals(old, options(true, true, 100, -1));
		assertEquals(old.hashCode(), options(true, true, 100, 0).hashCode());
		assertNotEquals(old, options(true, true, 100, 1));
	}

	@ParameterizedTest
	@CsvSource({"-1,0", "0,0", "45,0.45", "100,1", "101,1"})
	void scalesAndClamps(int value, float expected) {
		assertEquals(expected, HdCaustics.strength(options(true, true, 100, value),
				HdEnvironment.DEFAULT, false, true), 0.00001f);
	}

	@Test
	void onlySunlitDepthWaterWithACapture() {
		HdSettings on = options(true, true, 100, 100);
		HdEnvironment outside = HdEnvironment.DEFAULT;
		assertEquals(0f, HdCaustics.strength(on, outside, true, true));
		assertEquals(0f, HdCaustics.strength(on, outside, false, false));
		assertEquals(0f, HdCaustics.strength(options(false, true, 100, 100), outside, false, true));
		assertEquals(0f, HdCaustics.strength(options(true, false, 100, 100), outside, false, true));
		assertEquals(0f, HdCaustics.strength(options(true, true, 0, 100), outside, false, true));
		assertEquals(0f, HdCaustics.strength(on, HdEnvironment.select(0, 0, 0, false, 0, null), false, true));
		assertEquals(0f, HdCaustics.strength(on, HdEnvironment.select(0, 0, 0, true, 1, null), false, true));
	}
}
