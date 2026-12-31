package com.jagex.game.runetek5.client.render.hd;

import org.junit.jupiter.api.Test;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;

import static org.junit.jupiter.api.Assertions.*;

class HdAmbientOcclusionTest {
	private static HdSettings settings(boolean enabled, int amount) {
		return new HdSettings(enabled, false, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, amount);
	}

	@Test
	void disabledByDefaultAndIndependentOfLightsAndShadows() {
		assertEquals(new HdSettings(true, false, false, false, false, 100, 100), settings(true, -1));
		assertFalse(settings(true, 0).postProcessing());
		assertFalse(settings(false, 100).postProcessing());
		assertTrue(settings(true, 1).postProcessing());
		assertNotEquals(settings(true, 0), settings(true, 1));
		assertEquals(100, settings(true, 101).ambientOcclusion);
		assertEquals(settings(true, 100).hashCode(), settings(true, 101).hashCode());
	}

	@Test
	void onlyMatchingWorldDepthFormatsAndPerspectiveAreAccepted() {
		assertEquals(0, HdAmbientOcclusion.depthFormat(0, 0));
		assertEquals(0, HdAmbientOcclusion.depthFormat(32, 8));
		assertEquals(0, HdAmbientOcclusion.depthFormat(16, 8));
		assertEquals(GL14.GL_DEPTH_COMPONENT16, HdAmbientOcclusion.depthFormat(16, 0));
		assertEquals(GL14.GL_DEPTH_COMPONENT24, HdAmbientOcclusion.depthFormat(24, 0));
		assertEquals(GL30.GL_DEPTH24_STENCIL8, HdAmbientOcclusion.depthFormat(24, 8));
		float[] m = HdShadowMap.identity();
		assertFalse(HdAmbientOcclusion.perspective(m));
		m[11] = -1;
		m[10] = -1.01f;
		m[14] = -100;
		m[15] = 0;
		assertTrue(HdAmbientOcclusion.perspective(m));
		m[5] = 0;
		assertFalse(HdAmbientOcclusion.perspective(m));
	}

	@Test
	void qualityControlsSamplesWithinTheResolveBudget() {
		assertEquals(3, HdAmbientOcclusion.pairs(HdSettings.Quality.PERFORMANCE));
		assertEquals(5, HdAmbientOcclusion.pairs(HdSettings.Quality.BALANCED));
		assertEquals(8, HdAmbientOcclusion.pairs(HdSettings.Quality.HIGH));
		assertTrue(HdPostProcess.fitsDepth(2560, 1440, 2));
		assertTrue(HdPostProcess.fitsDepth(4096, 2048, 0));
		assertFalse(HdPostProcess.fitsDepth(4096, 2049, 0));
		assertFalse(HdPostProcess.fitsDepth(4096, 2048, 4));
		assertFalse(HdPostProcess.fitsDepth(Integer.MAX_VALUE, Integer.MAX_VALUE, 0));
	}
}
