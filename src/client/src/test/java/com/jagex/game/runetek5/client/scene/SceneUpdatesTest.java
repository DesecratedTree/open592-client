package com.jagex.game.runetek5.client.scene;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SceneUpdatesTest {

	@Test
	void buildAreaChangesAtMemoryThresholds() {
		assertEquals(0, SceneUpdates.maxBuildArea(95));
		assertEquals(2, SceneUpdates.maxBuildArea(96));
		assertEquals(2, SceneUpdates.maxBuildArea(127));
		assertEquals(3, SceneUpdates.maxBuildArea(128));
	}
}
