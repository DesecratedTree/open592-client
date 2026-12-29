package com.jagex.game.runetek5.client.render.hd;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HdSceneLightsTest {
	@Test
	void honoursPlaneFlags() {
		for (boolean below : new boolean[]{true, false}) {
			for (boolean above : new boolean[]{true, false}) {
				assertTrue(HdSceneLights.reaches(1, 1, below, above));
				assertEquals(below, HdSceneLights.reaches(0, 1, below, above));
				assertEquals(above, HdSceneLights.reaches(2, 1, below, above));
			}
		}
	}

	@Test
	void nearestVolumesWinWithStableTiesAndImmutableColours() {
		HdLightSelection lights = new HdLightSelection();
		lights.begin(100, 0, 0);
		for (int x : new int[]{130, 120, 80, 140, 110, 160}) {
			lights.offer(new Object(), 0, x, 0, 0, 0xff0000, 0.5F, 10);
		}
		HdPointLights selected = lights.finish(20);
		assertEquals(4, selected.getCount());
		lights.reset();
		lights.offer(new Object(), 0, 150, 0, 0, 255, 1, 100);
		assertEquals(150, lights.finish(20).getX(0));
		assertEquals(110, selected.getX(0));
		assertEquals(120, selected.getX(1));
		assertEquals(80, selected.getX(2));
		assertEquals(130, selected.getX(3));
		assertEquals(0.5F, selected.getColourR(0));
		lights.reset();
		lights.offer(new Object(), 0, 1, 1, 1, 255, Float.NaN, 10);
		lights.offer(new Object(), 0, 1, 1, 1, 255, 1, 0);
		assertSame(HdPointLights.NONE, lights.finish(20));
	}

	@Test
	void independentLightsRespectStrengthBounds() {
		assertFalse(new HdSettings(true, true, true, true, false, 100, 100).usePointLights());
		assertTrue(new HdSettings(true, true, true, true, true, 100, 100).usePointLights());
		assertTrue(settings(false, HdSettings.PointLights.ON, 201).usePointLights());
		assertEquals(200, settings(false, HdSettings.PointLights.ON, 201).pointLightStrength);
		assertFalse(settings(true, HdSettings.PointLights.OFF, 100).usePointLights());
		assertFalse(settings(true, HdSettings.PointLights.ON, -1).usePointLights());
	}

	private HdSettings settings(boolean shadows, HdSettings.PointLights mode, int gain) {
		return new HdSettings(true, true, true, true, shadows, 100, 100, true, false, false, false,
				HdSettings.Quality.BALANCED, mode, gain);
	}
}
