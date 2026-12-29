package com.jagex.game.runetek5.client.render.gpu;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GpuDistanceTest {
	@Test void wheelFollowsVanillaDirectionAndClampsToScene() {
		assertEquals(48, GpuDistance.wheel(50, -1, 40));
		assertEquals(54, GpuDistance.wheel(50, 2, 40));
		assertEquals(64, GpuDistance.wheel(184, -1, 40));
		assertEquals(66, GpuDistance.wheel(50, Integer.MAX_VALUE, 40));
		assertEquals(1, GpuDistance.wheel(50, Integer.MIN_VALUE, 40));
		assertEquals(50, GpuDistance.wheel(50, 1, 0));
	}

	@Test void configEasesAndReactivationSnaps() {
		GpuDistance d = new GpuDistance();
		d.configure(50, true);
		d.configure(30, false);
		assertFalse(d.step(0));
		for (int i = 0; i < 100; i++) {
			int last = d.radius(60);
			d.step(20);
			assertTrue(d.radius(60) <= last && d.radius(60) >= 30);
		}
		assertEquals(30, d.radius(60));
		d.configure(90, true);
		assertEquals(60, d.radius(60));
	}
}
