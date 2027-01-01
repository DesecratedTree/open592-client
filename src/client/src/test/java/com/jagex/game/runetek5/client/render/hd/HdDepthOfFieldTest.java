package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.client.camera.CameraZoom;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HdDepthOfFieldTest {
	private static HdSettings settings(boolean enabled, int amount) {
		return new HdSettings(enabled, false, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false,
				null, null, amount);
	}

	@BeforeEach
	void resetCameraZoom() {
		CameraZoom.reset();
	}

	@Test
	void disabledByDefaultAndIndependentOfLightsAndShadows() {
		assertEquals(new HdSettings(true, false, false, false, false, 100, 100), settings(true, 0));
		assertFalse(settings(true, 0).postProcessing());
		assertFalse(settings(false, 100).postProcessing());
		assertTrue(settings(true, 1).postProcessing());
		assertNotEquals(settings(true, 0), settings(true, 1));
		assertEquals(0, settings(true, -5).depthOfField);
		assertEquals(100, settings(true, 150).depthOfField);
		assertEquals(settings(true, 100).hashCode(), settings(true, 150).hashCode());
		assertTrue(settings(true, 50).toString().contains("depthOfField=50"));
	}

	@Test
	void qualityControlsSamplesWithinTheBlurBudget() {
		int performance = HdDepthOfField.samples(HdSettings.Quality.PERFORMANCE);
		int balanced = HdDepthOfField.samples(HdSettings.Quality.BALANCED);
		int high = HdDepthOfField.samples(HdSettings.Quality.HIGH);
		assertTrue(performance > 0 && performance < balanced && balanced < high);
		assertEquals(HdDepthOfField.MAX_SAMPLES, high);
		assertEquals(0F, HdDepthOfField.maxBlurPixels(1080, 0), 0.0001F);
		assertEquals(4.86F, HdDepthOfField.maxBlurPixels(1080, 100), 0.0001F);
		assertEquals(2F, HdDepthOfField.maxBlurPixels(0, 100), 0.0001F);
		assertEquals(8F, HdDepthOfField.maxBlurPixels(100000, 100), 0.0001F);
		assertEquals(0.5F, HdDepthOfField.maxBlurPixels(1080, 1), 0.0001F);
		assertEquals(0.5F, HdDepthOfField.maxBlurPixels(1080, 5), 0.0001F);
		assertEquals(0.972F, HdDepthOfField.maxBlurPixels(1080, 20), 0.0001F);
		assertTrue(HdDepthOfField.maxBlurPixels(1080, 5) < HdDepthOfField.maxBlurPixels(1080, 50));
		assertTrue(HdDepthOfField.maxBlurPixels(1080, 50) < HdDepthOfField.maxBlurPixels(1080, 100));
		assertEquals(HdDepthOfField.maxBlurPixels(1080, 100),
				HdDepthOfField.maxBlurPixels(1080, 150), 0.0001F);
	}

	@Test
	void focusFollowsPitchAwareCameraDistance() {
		assertEquals(1540F, HdDepthOfField.focusDistance(0), 0.0001F);
		assertEquals(2077F, HdDepthOfField.focusDistance(1024), 0.0001F);
		assertEquals(2615F, HdDepthOfField.focusDistance(2048), 0.0001F);
		assertEquals(3152F, HdDepthOfField.focusDistance(3072), 0.0001F);
		for (int pitch : new int[] {0, 1024, 2048, 3072}) {
			assertTrue(HdDepthOfField.focusDistance(pitch) > CameraZoom.computeDistance(pitch),
					"player must stay in front of the blur start at pitch " + pitch);
		}
		float focus = HdDepthOfField.focusDistance(2048);
		assertEquals(focus * 0.65F, HdDepthOfField.range(focus), 0.0001F);
		assertEquals(512F, HdDepthOfField.range(100F), 0.0001F);
	}

	@Test
	void activeNeedsEnabledDepthAndNonZeroStrength() {
		assertTrue(HdDepthOfField.active(settings(true, 50), true));
		assertFalse(HdDepthOfField.active(settings(true, 50), false));
		assertFalse(HdDepthOfField.active(settings(false, 50), true));
		assertFalse(HdDepthOfField.active(settings(true, 0), true));
		assertFalse(HdDepthOfField.active(null, true));
	}

	@Test
	void depthOfFieldRunsThroughThePostPassOnly() {
		HdCapabilities full = new HdCapabilities(3, 0, true, true, true, true, true, true, true);
		HdCapabilities legacy = new HdCapabilities(2, 1, true, true, true, true, true, true, true);
		HdSettings on = settings(true, 50);
		HdPlan plan = HdPlan.plan(on, full);
		assertTrue(plan.isAnyEnabled());
		assertTrue(plan.postProcessing());
		assertEquals("post", plan.describe());
		assertFalse(plan.withoutPost().isAnyEnabled());
		assertEquals(HdPlan.NONE, HdPlan.plan(on, legacy));
		assertEquals(HdPlan.NONE, HdPlan.plan(on, HdCapabilities.NONE));
		assertEquals(HdPlan.NONE, HdPlan.plan(settings(false, 100), full));
	}
}
