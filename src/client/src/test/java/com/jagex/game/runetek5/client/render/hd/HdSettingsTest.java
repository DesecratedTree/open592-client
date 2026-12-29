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
