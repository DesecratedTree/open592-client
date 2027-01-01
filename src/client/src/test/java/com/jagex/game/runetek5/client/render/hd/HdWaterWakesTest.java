package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HdWaterWakesTest {
	private final HdWaterWakes wakes = new HdWaterWakes();
	private final HdWaterLevels water = new HdWaterLevels(16, 8);
	private final Object actor = new Object();

	private void frame(long time) {
		wakes.begin(time);
		wakes.water(water);
	}

	HdWaterWakesTest() {
		for (int tile = 8; tile < 16; tile++) water.record(tile, 20, 20, 20);
		frame(0);
	}

	@ParameterizedTest
	@CsvSource({"-220,0", "11,0", "12,1", "20,1", "116,1", "117,0"})
	void onlyWadingHeights(int y, int expected) {
		wakes.observe(actor, 0, y, 128);
		wakes.observe(actor, 40, y, 128);
		assertEquals(expected, wakes.size());
	}

	@Test
	void tileLookupRejectsDryTilesAndRowWrap() {
		assertEquals(20, water.heightAt(1023, 255));
		assertEquals(HdWaterLevels.NONE, water.heightAt(1024, 0));
		assertEquals(HdWaterLevels.NONE, water.heightAt(-1, 128));
		assertEquals(HdWaterLevels.NONE, water.heightAt(64, 127));
		assertEquals(HdWaterLevels.NONE, water.heightAt(64, 256));
	}

	@Test
	void crossingActorsDoNotShareMovement() {
		Object npc = new Object();
		wakes.observe(actor, 0, 20, 128);
		wakes.observe(npc, 60, 20, 128);
		frame(100);
		wakes.observe(npc, 20, 20, 128);
		wakes.observe(actor, 40, 20, 128);
		assertEquals(2, wakes.size());
	}

	@Test
	void samplingRateDoesNotChangeSpacing() {
		for (int step : new int[]{1, 4, 30, 120}) {
			wakes.clear();
			for (int x = 0; x <= 120; x += step) {
				frame(x);
				wakes.observe(actor, x, 20, 128);
			}
			assertEquals(3, wakes.size());
		}
	}

	@Test
	void noTrailAcrossTeleportsDryGroundOrGaps() {
		wakes.observe(actor, 0, 20, 128);
		wakes.observe(actor, 400, 20, 128);
		wakes.observe(actor, 430, 20, 127);
		wakes.observe(actor, 480, 20, 128);
		frame(251);
		wakes.observe(actor, 560, 20, 128);
		wakes.observe(actor, 560, 20, 128);
		assertEquals(0, wakes.size());
	}

	@Test
	void boundedTrailExpiresAndResets() {
		for (int x = 0; x < 1000; x += 40) wakes.observe(actor, x, 20, 128);
		assertEquals(HdWaterWakes.LIMIT, wakes.size());
		frame(HdWaterWakes.LIFETIME - 1);
		assertEquals(HdWaterWakes.LIMIT, wakes.size());
		frame(HdWaterWakes.LIFETIME);
		assertEquals(0, wakes.size());
		wakes.observe(actor, 0, 20, 128);
		wakes.observe(actor, 40, 20, 128);
		frame(0);
		assertEquals(0, wakes.size());
	}
}
