package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HdWaterImpactTest {
	private final HdWaterLevels water = new HdWaterLevels(3, 3);

	HdWaterImpactTest() {
		water.record(1, 0, 0, 0);
		water.select(new int[]{0, 1, 2}, 3);
	}

	@ParameterizedTest
	@CsvSource({"-240,-220,0", "-30,-1,0", "-30,0,1", "0,15,0", "15,-15,0", "0,0,0", "-1,1,1"})
	void onlyDownwardCrossingsSplash(int from, int to, int expected) {
		HdWaterWakes wakes = new HdWaterWakes();
		wakes.water(water);
		wakes.impact(160, from, 64, 160, to, 64);
		assertEquals(expected, wakes.size());
	}

	@Test
	void fastShotUsesIntersectionEvenWhenBothEndsAreDry() {
		assertEquals(0, water.firstCrossing(32, -40, 64, 352, 40, 64));
		assertEquals(HdWaterLevels.NONE, water.firstCrossing(32, -10, 64, 352, 90, 64));
		assertEquals(HdWaterLevels.NONE, water.firstCrossing(160, -1, -0.5, 160, 1, -0.5));
	}

	@Test
	void nearestCrossingWinsRegardlessOfSelectionOrder() {
		water.record(2, 50, 50, 50);
		water.select(new int[]{2, 1}, 2);
		assertEquals(0, water.firstCrossing(0, -60, 64, 384, 80, 64));
	}

	@Test
	void overlappingLayersShareTheWakeBudgetAndExpire() {
		HdWaterWakes wakes = new HdWaterWakes();
		HdWaterLevels deeper = new HdWaterLevels(3, 3);
		deeper.record(1, 10, 10, 10);
		deeper.select(new int[]{1}, 1);
		wakes.water(deeper);
		wakes.water(water);
		wakes.impact(192, -40, 64, 192, 20, 64);
		assertEquals(1, wakes.size());
		for (int i = 0; i < 30; i++) wakes.impact(192, -40, 64, 192, 20, 64);
		assertEquals(HdWaterWakes.LIMIT, wakes.size());
		wakes.begin(HdWaterWakes.LIFETIME);
		assertEquals(0, wakes.size());
	}
}
