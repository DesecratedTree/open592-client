package com.jagex.game.runetek5.client.render.hd;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HdWaterLevelsTest {
	@Test
	void picksCommonVisibleLevelsWithStableTiesAndIgnoresSlopes() {
		HdWaterLevels levels = new HdWaterLevels(5, 5);
		levels.record(0, 20, 20, 20);
		levels.record(1, 40, 40, 40);
		levels.record(2, -5, -5, -5);
		levels.record(3, 40, 40, 40);
		levels.record(4, 0, 1, 0);
		levels.select(new int[]{4, 0, 1, 2, 3}, 5);
		assertEquals(40, levels.first);
		assertEquals(-5, levels.second);
		levels.select(new int[]{4, 0, 2}, 2);
		assertEquals(20, levels.first);
		assertEquals(HdWaterLevels.NONE, levels.second);
		levels.select(new int[0], 0);
		assertEquals(HdWaterLevels.NONE, levels.first);
	}
}
