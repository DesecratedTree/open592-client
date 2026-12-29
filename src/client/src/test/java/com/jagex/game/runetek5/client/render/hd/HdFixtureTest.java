package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("117 HD fixed terrain/model/light fixture")
class HdFixtureTest {

	private static final HdCapabilities FULL = new HdCapabilities(4, 6, true, true, true, true, true, true, true);

	private static byte[] solid(int red, int green, int blue) {
		byte[] pixels = new byte[HdFixture.WIDTH * HdFixture.HEIGHT * 4];
		for (int index = 0; index < pixels.length; index += 4) {
			pixels[index] = (byte) red;
			pixels[index + 1] = (byte) green;
			pixels[index + 2] = (byte) blue;
			pixels[index + 3] = (byte) 255;
		}
		return pixels;
	}

	private static void addRegion(byte[] pixels, int x0, int y0, int x1, int y1, int dr, int dg, int db) {
		for (int y = y0; y < y1; y++) {
			for (int x = x0; x < x1; x++) {
				int offset = (y * HdFixture.WIDTH + x) * 4;
				pixels[offset] = (byte) Math.min(255, (pixels[offset] & 0xFF) + dr);
				pixels[offset + 1] = (byte) Math.min(255, (pixels[offset + 1] & 0xFF) + dg);
				pixels[offset + 2] = (byte) Math.min(255, (pixels[offset + 2] & 0xFF) + db);
			}
		}
	}

	@Test
	@DisplayName("fixture lights toggle follows factory gating")
	void fixtureSettings_shouldFollowLightsToggle() {
		HdPlan off = HdPlan.plan(HdFixture.SETTINGS_LIGHTS_OFF, FULL);
		HdPlan on = HdPlan.plan(HdFixture.SETTINGS_LIGHTS_ON, FULL);
		assertTrue(off.isTerrain());
		assertTrue(off.isModels());
		assertFalse(off.isLights());
		assertFalse(off.isShadows());
		assertTrue(on.isLights());
		assertTrue(on.isShadows());
		assertEquals("terrain,models,shadows,lights", on.describe());
	}

	@Test
	@DisplayName("fixture exposes one fixed warm point light")
	void lights_shouldBuildFixedWarmLight() {
		HdPointLights lights = HdFixture.lights();
		assertEquals(1, lights.getCount());
		assertEquals(HdFixture.LIGHT_X, lights.getX(0));
		assertEquals(HdFixture.LIGHT_Y, lights.getY(0));
		assertEquals(HdFixture.LIGHT_Z, lights.getZ(0));
		assertEquals(HdFixture.LIGHT_R, lights.getColourR(0));
		assertEquals(HdFixture.LIGHT_G, lights.getColourG(0));
		assertEquals(HdFixture.LIGHT_B, lights.getColourB(0));
		assertEquals(HdFixture.LIGHT_RADIUS, lights.getRadius(0));
	}

	@Test
	@DisplayName("a warm near-light change passes pixel verification")
	void verifyPointLight_shouldAcceptLitFixture() {
		byte[] unlit = solid(80, 80, 80);
		byte[] lit = solid(80, 80, 80);
		addRegion(lit, HdFixture.NEAR_X0, HdFixture.NEAR_Y0, HdFixture.NEAR_X1, HdFixture.NEAR_Y1, 80, 50, 30);
		addRegion(lit, HdFixture.FAR_X0, HdFixture.FAR_Y0, HdFixture.FAR_X1, HdFixture.FAR_Y1, 5, 3, 2);
		HdFixture.Metrics metrics = HdFixture.verifyPointLight("test", unlit, lit);
		assertTrue(metrics.changedPixels > 0);
		assertTrue(metrics.nearBrightnessDelta >= HdFixture.MIN_NEAR_BRIGHTNESS_DELTA);
		assertTrue(metrics.nearRedDelta > metrics.nearBlueDelta);
	}

	@Test
	@DisplayName("identical images, dark lit regions and overly bright far regions fail")
	void verifyPointLight_shouldRejectBadPixels() {
		byte[] base = solid(80, 80, 80);
		assertThrows(AssertionError.class, () -> HdFixture.verifyPointLight("same", base, solid(80, 80, 80)));

		byte[] dim = solid(80, 80, 80);
		addRegion(dim, HdFixture.NEAR_X0, HdFixture.NEAR_Y0, HdFixture.NEAR_X1, HdFixture.NEAR_Y1, 10, 5, 2);
		assertThrows(AssertionError.class, () -> HdFixture.verifyPointLight("dim", base, dim));

		byte[] cold = solid(80, 80, 80);
		addRegion(cold, HdFixture.NEAR_X0, HdFixture.NEAR_Y0, HdFixture.NEAR_X1, HdFixture.NEAR_Y1, 30, 50, 80);
		assertThrows(AssertionError.class, () -> HdFixture.verifyPointLight("cold", base, cold));

		byte[] farLit = solid(80, 80, 80);
		addRegion(farLit, HdFixture.NEAR_X0, HdFixture.NEAR_Y0, HdFixture.NEAR_X1, HdFixture.NEAR_Y1, 80, 50, 30);
		addRegion(farLit, HdFixture.FAR_X0, HdFixture.FAR_Y0, HdFixture.FAR_X1, HdFixture.FAR_Y1, 80, 50, 30);
		assertThrows(AssertionError.class, () -> HdFixture.verifyPointLight("far", base, farLit));
	}

	@Test
	@DisplayName("identical fixture runs pass and changed buffers fail determinism")
	void verifyDeterministic_shouldCompareAllPasses() {
		byte[] shadowed = solid(1, 2, 3);
		HdFixture.Result first = new HdFixture.Result(solid(1, 2, 3), solid(4, 5, 6), solid(7, 8, 9),
				solid(10, 11, 12), shadowed, solid(7, 8, 9), true);
		HdFixture.Result second = new HdFixture.Result(solid(1, 2, 3), solid(4, 5, 6), solid(7, 8, 9),
				solid(10, 11, 12), solid(1, 2, 3), solid(7, 8, 9), true);
		HdFixture.verifyDeterministic(first, second);

		byte[] changed = solid(10, 11, 12);
		changed[0]++;
		HdFixture.Result third = new HdFixture.Result(solid(1, 2, 3), solid(4, 5, 6), solid(7, 8, 9),
				changed, solid(1, 2, 3), solid(7, 8, 9), true);
		assertThrows(AssertionError.class, () -> HdFixture.verifyDeterministic(first, third));
		byte[] changedShadow = solid(1, 2, 3);
		changedShadow[0]++;
		HdFixture.Result fourth = new HdFixture.Result(solid(1, 2, 3), solid(4, 5, 6), solid(7, 8, 9),
				solid(10, 11, 12), changedShadow, solid(7, 8, 9), true);
		assertThrows(AssertionError.class, () -> HdFixture.verifyDeterministic(first, fourth));
		assertThrows(AssertionError.class, () -> HdFixture.verifyDeterministic(null, second));
		assertThrows(AssertionError.class, () -> HdFixture.verifyPointLight("short", new byte[] {0}, solid(80, 80, 80)));
	}

	@Test
	@DisplayName("shadow verification accepts only darkening and rejects brighter or unchanged passes")
	void verifyShadowEffect_shouldRequireDarkeningOnly() {
		byte[] base = solid(120, 110, 100);
		byte[] dark = solid(120, 110, 100);
		addRegion(dark, 10, 10, 20, 20, -60, -55, -50);
		HdFixture.ShadowMetrics metrics = HdFixture.verifyShadowEffect("ok", base, dark);
		assertEquals(100, metrics.darkerPixels);
		assertEquals(0, metrics.brighterPixels);
		assertTrue(metrics.maxDarkening > 100);

		byte[] weak = solid(120, 110, 100);
		addRegion(weak, 10, 10, 11, 11, -3, -3, -3);
		assertThrows(AssertionError.class, () -> HdFixture.verifyShadowEffect("weak", base, weak));

		byte[] bright = solid(120, 110, 100);
		addRegion(bright, 10, 10, 20, 20, -60, -55, -50);
		bright[0] = (byte) 200;
		assertThrows(AssertionError.class, () -> HdFixture.verifyShadowEffect("bright", base, bright));

		assertThrows(AssertionError.class, () -> HdFixture.verifyShadowEffect("short", base, new byte[] {0}));
	}
}
