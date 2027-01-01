package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("117 HD settings")
class HdSettingsTest {

	@Test
	@DisplayName("disabled default carries stock-safe flags")
	void disabledDefault_shouldBeOff() {
		assertFalse(HdSettings.DISABLED.isEnabled());
		assertEquals(100, HdSettings.DISABLED.getSunStrength());
		assertEquals(100, HdSettings.DISABLED.getAmbientStrength());
	}

	@ParameterizedTest(name = "clampPercent({0}) == {1}")
	@CsvSource({
		"-5, 0",
		"0, 0",
		"100, 100",
		"200, 200",
		"500, 200"
	})
	@DisplayName("light strength clamps to 0..200 percent")
	void clampPercent_shouldPinToRange(int input, int expected) {
		assertEquals(expected, HdSettings.clampPercent(input));
	}

	@Test
	@DisplayName("constructor clamps both light strengths")
	void constructor_shouldClampLightStrengths() {
		HdSettings settings = new HdSettings(true, true, false, false, false, -40, 900);
		assertEquals(0, settings.getSunStrength());
		assertEquals(200, settings.getAmbientStrength());
	}

	@Test
	@DisplayName("quality shadow budgets are ordered and fixed")
	void quality_shouldExposeFixedCasterBudgets() {
		assertEquals(128, HdSettings.Quality.PERFORMANCE.casterBudget);
		assertEquals(640, HdSettings.Quality.BALANCED.casterBudget);
		assertEquals(1024, HdSettings.Quality.HIGH.casterBudget);
		assertEquals(8, HdSettings.Quality.PERFORMANCE.bloomDivisor);
		assertEquals(4, HdSettings.Quality.BALANCED.bloomDivisor);
		assertEquals(2, HdSettings.Quality.HIGH.bloomDivisor);
	}

	@Test
	@DisplayName("constructor clamps lightning and equality includes it")
	void constructor_shouldClampLightning() {
		HdSettings base = new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 50, 0, 20);
		assertEquals(20, base.lightning);
		assertEquals(100, new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 50, 0, 500).lightning);
		assertEquals(0, new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 50, 0, -5).lightning);
		HdSettings other = new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 50, 0, 21);
		assertNotEquals(base, other);
		assertTrue(base.toString().contains("lightning=20"));
		HdSettings old = new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 50, 0);
		assertEquals(0, old.lightning);
	}

	@Test
	@DisplayName("constructor carries water reflections and equality includes it")
	void constructor_shouldCarryWaterSpecular() {
		HdSettings on = new HdSettings(true, true, false, true, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, HdSettings.Sky.CLEAR, -1, 0, 0, 0, 0, 0, true);
		HdSettings same = new HdSettings(true, true, false, true, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, HdSettings.Sky.CLEAR, -1, 0, 0, 0, 0, 0, true);
		HdSettings off = new HdSettings(true, true, false, true, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, HdSettings.Sky.CLEAR, -1, 0, 0, 0, 0, 0, false);
		assertTrue(on.waterSpecular);
		assertFalse(off.waterSpecular);
		assertNotEquals(on, off);
		assertEquals(on, same);
		assertEquals(on.hashCode(), same.hashCode());
		assertTrue(on.toString().contains("waterSpecular=true"));
		HdSettings old = new HdSettings(true, true, false, true, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, HdSettings.Sky.CLEAR, -1, 0, 0, 0, 0, 0);
		assertFalse(old.waterSpecular);
	}

	@Test
	@DisplayName("constructor carries seasonal theme and equality includes it")
	void constructor_shouldCarrySeasonalTheme() {
		HdSettings winter = new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false,
				HdSettings.SeasonalTheme.WINTER, HdSettings.SeasonalHemisphere.SOUTHERN);
		HdSettings same = new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false,
				HdSettings.SeasonalTheme.WINTER, HdSettings.SeasonalHemisphere.SOUTHERN);
		HdSettings northern = new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false,
				HdSettings.SeasonalTheme.WINTER, HdSettings.SeasonalHemisphere.NORTHERN);
		assertEquals(winter, same);
		assertEquals(winter.hashCode(), same.hashCode());
		assertNotEquals(winter, northern);
		assertTrue(winter.toString().contains("seasonalTheme=WINTER"));
		HdSettings nulls = new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false, null, null);
		assertEquals(HdSettings.SeasonalTheme.SUMMER, nulls.seasonalTheme);
		assertEquals(HdSettings.SeasonalHemisphere.NORTHERN, nulls.seasonalHemisphere);
	}

	@Test
	@DisplayName("constructor clamps depth of field and equality includes it")
	void constructor_shouldClampDepthOfField() {
		HdSettings base = new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false, null, null, 40);
		assertEquals(40, base.depthOfField);
		assertEquals(100, new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false, null, null, 500).depthOfField);
		assertEquals(0, new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false, null, null, -5).depthOfField);
		assertNotEquals(base, new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false, null, null, 41));
		assertTrue(base.toString().contains("depthOfField=40"));
		HdSettings old = new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false, null, null);
		assertEquals(0, old.depthOfField);
	}

	@Test
	@DisplayName("constructor clamps color adjustments and equality includes them")
	void constructor_shouldClampColorAdjustments() {
		HdSettings base = new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false, null, null, 0,
				150, 80, 120);
		assertEquals(150, base.brightness);
		assertEquals(80, base.saturation);
		assertEquals(120, base.contrast);
		assertEquals(25, new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false, null, null, 0,
				-10, 500, -5).brightness);
		assertEquals(200, new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false, null, null, 0,
				-10, 500, -5).saturation);
		assertEquals(0, new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false, null, null, 0,
				-10, 500, -5).contrast);
		assertTrue(new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false, null, null, 0,
				150, 80, 120).toString().contains("brightness=150"));
		HdSettings old = new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false, null, null, 0);
		assertEquals(100, old.brightness);
		assertEquals(100, old.saturation);
		assertEquals(100, old.contrast);
		assertFalse(old.postProcessing());
	}

	@Test
	@DisplayName("equal values compare equal and differ when any toggle changes")
	void equals_shouldCompareAllFields() {
		HdSettings a = new HdSettings(true, true, false, false, false, 80, 60);
		HdSettings b = new HdSettings(true, true, false, false, false, 80, 60);
		HdSettings c = new HdSettings(true, false, false, false, false, 80, 60);
		assertEquals(a, b);
		assertEquals(a.hashCode(), b.hashCode());
		assertNotEquals(a, c);
		assertTrue(a.toString().contains("terrain=true"));
	}
}
