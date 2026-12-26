package com.jagex.game.runetek5.client.camera;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CameraTransitionTest {
	@Test
	void matchesLegacyCurveForEveryTick() {
		float previous = 0;
		for (int tick = 0; tick <= 100; tick++) {
			float expected = 1.0F - (float) ((100 - tick) * (-tick + 100) * (100 - tick)) / 1000000.0F;
			float progress = CameraTransition.progress(tick);
			assertEquals(expected, progress);
			assertTrue(progress >= previous && progress <= 1.0F);
			previous = progress;
		}
		assertEquals(0.875F, CameraTransition.progress(50));
	}

	@Test
	void yawWrapsInBothDirectionsAndPreservesHalfTurnSign() {
		assertEquals(0, CameraTransition.interpolateYaw(16380, 4, 0.5F));
		assertEquals(0, CameraTransition.interpolateYaw(4, 16380, 0.5F));
		assertEquals(4096, CameraTransition.interpolateYaw(0, 8192, 0.5F));
		assertEquals(4096, CameraTransition.interpolateYaw(8192, 0, 0.5F));
		assertEquals(16380, CameraTransition.interpolateYaw(4, 16380, 1.0F));
	}
}
