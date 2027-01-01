package com.jagex.game.runetek5.client.render.hd;

import static com.jagex.game.runetek5.client.render.hd.HdEnvironment.Kind.INTERIOR;
import static com.jagex.game.runetek5.client.render.hd.HdEnvironment.Kind.OUTDOOR;
import static com.jagex.game.runetek5.client.render.hd.HdEnvironment.Kind.UNDERWATER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HdSnowTest {
	@Test
	void depthFollowsTimeAndIntensity() {
		HdSnow snow = new HdSnow();
		for (int i = 0; i <= 450; i++) snow.begin(i * 100L, OUTDOOR, 50, 100);
		assertEquals(0.5f, snow.visible, 1e-5f);
		for (int i = 46; i <= 70; i++) snow.begin(i * 1000L, OUTDOOR, 100, 0);
		assertEquals(1f, snow.visible);
		for (int i = 71; i <= 130; i++) snow.begin(i * 1000L, OUTDOOR, 0, 0);
		assertEquals(0f, snow.visible);
	}

	@Test
	void indoorsPausesAndRainAcceleratesMelt() {
		HdSnow snow = new HdSnow();
		for (int i = 0; i <= 45; i++) snow.begin(i * 1000L, OUTDOOR, 100, 0);
		snow.begin(46000, INTERIOR, 0, 0);
		assertEquals(0f, snow.visible);
		snow.begin(90000, UNDERWATER, 0, 0);
		snow.begin(90000, OUTDOOR, 0, 0);
		assertEquals(1f, snow.visible);
		for (int i = 91; i <= 105; i++) snow.begin(i * 1000L, OUTDOOR, 0, 100);
		assertEquals(0f, snow.visible);
		snow.begin(1000000, OUTDOOR, 100, 0);
		assertEquals(1f / 45, snow.visible, 1e-6f);
		snow.clear();
		assertEquals(0f, snow.visible);
	}

	@Test
	void footstepsAlternateAndDoNotConnectTeleports() {
		HdFootprints trail = new HdFootprints();
		trail.move(0, 0, 0, 0, 0);
		trail.move(100, 50, 0, 0, 0);
		assertEquals(0, trail.count);
		trail.move(200, 128, 0, 0, 0);
		assertEquals(2, trail.count);
		assertEquals(58f, trail.x[1]);
		assertEquals(116f, trail.x[0]);
		assertTrue(trail.z[1] * trail.z[0] < 0);
		trail.move(300, 128, 0, 0, 0);
		assertEquals(2, trail.count);
		trail.move(400, 1000, 0, 0, 0);
		assertEquals(0, trail.count);
		for (int i = 1; i <= 10; i++) trail.move(400 + i * 100, 1000, 128 * i, 0, 0);
		assertEquals(HdFootprints.LIMIT, trail.count);
		for (int i = 1; i <= 4; i++) trail.move(1400 + i * 1000, 1000, 1280, 0, 100);
		assertEquals(0, trail.count);
		trail.move(5500, 1000, 1408, 1, 0);
		assertEquals(0, trail.count);
	}

	@Test
	void npcsHaveIndependentStridesAndCannotEvictPlayerPrints() {
		HdFootprints trail = new HdFootprints();
		Object a = new Object(), b = new Object();
		trail.move(0, 0, 0, 0, 0);
		trail.observeNpc(a, 0, 300, 0);
		trail.observeNpc(b, 0, 600, 0);
		trail.move(100, 128, 0, 0, 0);
		trail.observeNpc(a, 58, 300, 0);
		trail.observeNpc(b, 58, 600, 0);
		assertEquals(4, trail.count);
		assertEquals(611f, trail.z[0]);
		assertEquals(311f, trail.z[1]);
		trail.observeNpc(a, 116, 300, 0);
		assertEquals(289f, trail.z[0]);
		trail.observeNpc(a, 116, 300, 0);
		trail.observeNpc(b, 116, 600, 1);
		trail.observeNpc(a, 900, 300, 0);
		assertEquals(5, trail.count);
		for (int i = 1; i <= 12; i++) {
			trail.move(100 + i * 100, 128, 0, 0, 0);
			trail.observeNpc(a, 900 + 128 * i, 300, 0);
		}
		assertEquals(HdFootprints.LIMIT + 2, trail.count);
		assertEquals(58f, trail.x[trail.count - 1]);
		trail.observeNpc(b, 186, 600, 0);
		assertEquals(300f, trail.z[0], 11f);
		trail.move(1400, 128, 0, 1, 0);
		trail.observeNpc(a, 2450, 300, 1);
		assertEquals(0, trail.count);
	}

	@Test
	void lightWeatherSkipsUnusedBatches() {
		assertEquals(0, HdRain.batches(0));
		assertEquals(1, HdRain.batches(0.01f));
		assertEquals(2, HdRain.batches(0.25f));
		assertEquals(8, HdRain.batches(1));
	}
}
