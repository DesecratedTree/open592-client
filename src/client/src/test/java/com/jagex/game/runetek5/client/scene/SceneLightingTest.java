package com.jagex.game.runetek5.client.scene;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SceneLightingTest {
	@Test
	void edgeMasksDependOnOrientationAndAdjacentTiles() {
		for (boolean forward : new boolean[]{false, true}) {
			assertEquals(1, SceneLighting.edgeMask(forward, false, false));
			assertEquals(1, SceneLighting.edgeMask(forward, true, true));
			assertEquals(forward ? 4 : 3, SceneLighting.edgeMask(forward, true, false));
			assertEquals(forward ? 2 : 5, SceneLighting.edgeMask(forward, false, true));
		}
	}
}
