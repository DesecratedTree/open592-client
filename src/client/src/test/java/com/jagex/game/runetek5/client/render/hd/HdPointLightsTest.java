package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("117 HD native point-light snapshots")
class HdPointLightsTest {

	private static float[] light(float x, float y, float z, float r, float g, float b, float radius) {
		return new float[] {x, y, z, r, g, b, radius};
	}

	@Test
	void invalidEntriesDoNotConsumeSlots() {
		float[] raw = {0, 0, 0, 0, 0, 0, 10, 1, 2, 3, 1, 1, 1, 10};
		assertEquals(1, HdPointLights.select(raw, 2, 1).getX(0));
		assertSame(HdPointLights.NONE, HdPointLights.select(raw, 1, 1));
	}

	@Test
	@DisplayName("missing or empty snapshots become no lights")
	void select_shouldReturnNone_whenEmpty() {
		assertSame(HdPointLights.NONE, HdPointLights.select(null, 4, 4));
		assertSame(HdPointLights.NONE, HdPointLights.select(new float[0], 0, 4));
		assertSame(HdPointLights.NONE, HdPointLights.select(new float[7], 1, 0));
	}

	@Test
	@DisplayName("valid lights keep position, linear colour and radius")
	void select_shouldCopyValidLights() {
		float[] raw = light(1.0F, 2.0F, 3.0F, 0.5F, 0.25F, 1.0F, 64.0F);
		HdPointLights lights = HdPointLights.select(raw, 1, 4);
		assertEquals(1, lights.getCount());
		assertEquals(1.0F, lights.getX(0));
		assertEquals(2.0F, lights.getY(0));
		assertEquals(3.0F, lights.getZ(0));
		assertEquals(0.5F, lights.getColourR(0));
		assertEquals(0.25F, lights.getColourG(0));
		assertEquals(1.0F, lights.getColourB(0));
		assertEquals(64.0F, lights.getRadius(0));
	}

	@Test
	@DisplayName("invalid entries are skipped and the count is bounded")
	void select_shouldSkipInvalidAndBoundCount() {
		float[] raw = new float[7 * 5];
		// Valid light at x=4.
		System.arraycopy(light(4.0F, 5.0F, 6.0F, 1.0F, 0.5F, 0.25F, 16.0F), 0, raw, 0, 7);
		// Dark light: skipped.
		System.arraycopy(light(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 8.0F), 0, raw, 7, 7);
		// Valid light at x=7.
		System.arraycopy(light(7.0F, 8.0F, 9.0F, 1.0F, 1.0F, 1.0F, 32.0F), 0, raw, 14, 7);
		// Valid light at x=10.
		System.arraycopy(light(10.0F, 11.0F, 12.0F, 1.0F, 1.0F, 1.0F, 32.0F), 0, raw, 21, 7);
		// Fifth light is beyond the four-light bound.
		System.arraycopy(light(13.0F, 14.0F, 15.0F, 1.0F, 1.0F, 1.0F, 32.0F), 0, raw, 28, 7);
		HdPointLights lights = HdPointLights.select(raw, 5, 6);
		assertEquals(3, lights.getCount());
		assertEquals(4.0F, lights.getX(0));
		assertEquals(16.0F, lights.getRadius(0));
		assertEquals(7.0F, lights.getX(1));
		assertEquals(10.0F, lights.getX(2));
	}

	@Test
	@DisplayName("zero radius and NaN entries are skipped")
	void select_shouldSkipZeroRadiusAndNaNs() {
		float[] raw = new float[7 * 3];
		System.arraycopy(light(0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F), 0, raw, 0, 7);
		System.arraycopy(light(Float.NaN, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 8.0F), 0, raw, 7, 7);
		System.arraycopy(light(1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 8.0F), 0, raw, 14, 7);
		HdPointLights lights = HdPointLights.select(raw, 3, 4);
		assertEquals(1, lights.getCount());
		assertEquals(1.0F, lights.getX(0));
	}

	@Test
	@DisplayName("negative channels are clamped and available count limits entries")
	void select_shouldClampColourAndRespectAvailable() {
		float[] raw = new float[7 * 2];
		System.arraycopy(light(1.0F, 1.0F, 1.0F, -1.0F, 0.5F, -1.0F, 8.0F), 0, raw, 0, 7);
		System.arraycopy(light(2.0F, 2.0F, 2.0F, 1.0F, 1.0F, 1.0F, 8.0F), 0, raw, 7, 7);
		HdPointLights lights = HdPointLights.select(raw, 1, 4);
		assertEquals(1, lights.getCount());
		assertEquals(0.0F, lights.getColourR(0));
		assertEquals(0.5F, lights.getColourG(0));
		assertEquals(0.0F, lights.getColourB(0));
	}
}
