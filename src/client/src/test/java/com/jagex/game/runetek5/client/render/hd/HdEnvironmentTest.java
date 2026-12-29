package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("117 HD environment selection")
class HdEnvironmentTest {

	private static final float[] SUN = new float[]{0.0F, 1.0F, 0.0F};

	@Test
	@DisplayName("outdoor keeps the native scene sun direction and scales by plane")
	void select_shouldUseNativeSunForOutdoor() {
		HdEnvironment environment = HdEnvironment.select(3200, 3200, 0, false, 0.8F, SUN);
		assertEquals(HdEnvironment.Kind.OUTDOOR, environment.getKind());
		assertEquals(3200, environment.getRegionX());
		assertEquals(3200, environment.getRegionY());
		assertEquals(0, environment.getPlane());
		assertEquals(0.0F, environment.getSunX(), 0.0001F);
		assertEquals(1.0F, environment.getSunY(), 0.0001F);
		assertEquals(0.0F, environment.getSunZ(), 0.0001F);
		assertEquals(0.8F, environment.getEffectiveSunScale(), 0.0001F);
		assertEquals(1.0F, environment.getEffectiveAmbientScale(), 0.0001F);
	}

	@ParameterizedTest(name = "plane {0} -> sun {1}, ambient {2}")
	@CsvSource({
		"-1, 1.0, 1.0",
		"0, 1.0, 1.0",
		"1, 0.92, 0.92",
		"2, 0.85, 0.85",
		"3, 0.85, 0.85"
	})
	@DisplayName("upper planes dim sun and ambient consistently")
	void select_shouldDimByPlane(int plane, float sunScale, float ambientScale) {
		HdEnvironment environment = HdEnvironment.select(3000, 3100, plane, false, 1.0F, SUN);
		assertEquals(plane, environment.getPlane());
		assertEquals(sunScale, environment.getEffectiveSunScale(), 0.0001F);
		assertEquals(ambientScale, environment.getEffectiveAmbientScale(), 0.0001F);
	}

	@Test
	@DisplayName("underwater tints the sun blue and dims it")
	void select_shouldDetectUnderwater() {
		HdEnvironment environment = HdEnvironment.select(2600, 3300, 0, true, 0.9F, SUN);
		assertEquals(HdEnvironment.Kind.UNDERWATER, environment.getKind());
		assertEquals(0.9F * HdEnvironment.UNDERWATER_SUN_SCALE, environment.getEffectiveSunScale(), 0.0001F);
		assertEquals(HdEnvironment.UNDERWATER_AMBIENT_SCALE, environment.getEffectiveAmbientScale(), 0.0001F);
		assertTrue(environment.getSunTintB() > environment.getSunTintR());
		assertTrue(environment.getAmbientTintB() > environment.getAmbientTintR());
		assertTrue(environment.describe().contains("kind=UNDERWATER"));
		assertTrue(environment.describe().contains("region=2600,3300"));
	}

	@Test
	@DisplayName("no sun direction or dark brightness means interior")
	void select_shouldDetectInterior() {
		HdEnvironment zeroDirection = HdEnvironment.select(3100, 3400, 1, false, 0.5F,
			new float[]{0.0F, 0.0F, 0.0F});
		assertEquals(HdEnvironment.Kind.INTERIOR, zeroDirection.getKind());
		assertEquals(HdEnvironment.INTERIOR_SUN_SCALE * 0.5F * 0.92F,
			zeroDirection.getEffectiveSunScale(), 0.0001F);
		assertEquals(HdEnvironment.INTERIOR_AMBIENT_SCALE * 0.92F,
			zeroDirection.getEffectiveAmbientScale(), 0.0001F);

		HdEnvironment dark = HdEnvironment.select(3100, 3400, 0, false, 0.0F, SUN);
		assertEquals(HdEnvironment.Kind.INTERIOR, dark.getKind());
		assertEquals(0.0F, dark.getEffectiveSunScale(), 0.0F);
		assertEquals(HdEnvironment.INTERIOR_AMBIENT_SCALE, dark.getEffectiveAmbientScale(), 0.0001F);

		HdEnvironment nullDirection = HdEnvironment.select(3100, 3400, 0, false, 0.0F, null);
		assertEquals(HdEnvironment.Kind.INTERIOR, nullDirection.getKind());
	}

	@Test
	@DisplayName("downward native sun vectors are flipped upward")
	void select_shouldFlipDownwardNativeSun() {
		HdEnvironment environment = HdEnvironment.select(3256, 3160, 0, false, 1.0F,
			new float[]{-0.539F, -0.647F, -0.539F});
		assertEquals(HdEnvironment.Kind.OUTDOOR, environment.getKind());
		assertTrue(environment.getSunY() > 0.0F);
		assertEquals(0.539F, environment.getSunX(), 0.01F);
		assertEquals(0.647F, environment.getSunY(), 0.01F);
		assertEquals(0.539F, environment.getSunZ(), 0.01F);
		float length = (float) Math.sqrt(environment.getSunX() * environment.getSunX()
			+ environment.getSunY() * environment.getSunY()
			+ environment.getSunZ() * environment.getSunZ());
		assertEquals(1.0F, length, 0.0001F);
	}

	@Test
	@DisplayName("default fallback sun direction is normalized and upward")
	void select_shouldNormalizeAndClampInputs() {
		HdEnvironment environment = HdEnvironment.select(1, 2, 0, false, 5.0F,
			new float[]{3.0F, 4.0F, 0.0F});
		float length = (float) Math.sqrt(environment.getSunX() * environment.getSunX()
			+ environment.getSunY() * environment.getSunY()
			+ environment.getSunZ() * environment.getSunZ());
		assertEquals(1.0F, length, 0.0001F);
		assertEquals(0.6F, environment.getSunX(), 0.0001F);
		assertEquals(0.8F, environment.getSunY(), 0.0001F);
		// Brightness clamps to 1.0 in outdoor.
		assertEquals(1.0F, environment.getEffectiveSunScale(), 0.0001F);

		HdEnvironment malformed = HdEnvironment.select(1, 2, 0, false, Float.NaN,
			new float[]{Float.NaN, 1.0F, 0.0F});
		assertEquals(HdEnvironment.Kind.INTERIOR, malformed.getKind());
		assertEquals(0.0F, malformed.getEffectiveSunScale(), 0.0F);
		float fallbackLength = (float) Math.sqrt(malformed.getSunX() * malformed.getSunX()
			+ malformed.getSunY() * malformed.getSunY()
			+ malformed.getSunZ() * malformed.getSunZ());
		assertEquals(1.0F, fallbackLength, 0.0001F);
		assertTrue(malformed.getSunY() > 0.0F);
	}

	@Test
	@DisplayName("default environment is outdoor with no region and full scales")
	void default_shouldBeOutdoor() {
		assertSame(HdEnvironment.DEFAULT, HdEnvironment.DEFAULT);
		assertEquals(HdEnvironment.Kind.OUTDOOR, HdEnvironment.DEFAULT.getKind());
		assertEquals(1.0F, HdEnvironment.DEFAULT.getEffectiveSunScale(), 0.0001F);
		assertEquals(1.0F, HdEnvironment.DEFAULT.getEffectiveAmbientScale(), 0.0001F);
	}
}
