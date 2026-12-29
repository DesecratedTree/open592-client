package com.jagex.game.runetek5.client.render.hd;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HdMirrorFrustumTest {
	@Test
	void keepsIntersectingBoundsAndRejectsSubmergedOrOffscreenModels() {
		float[] m = {1,0,0,0, 0,1,0,0, 0,0,1,0, 0,0,0,1};
		HdMirrorFrustum camera = new HdMirrorFrustum();
		camera.set(m, m, 0);
		assertFalse(camera.outside(m, 1, -1, 1));
		assertTrue(camera.outside(m, 1, 1, 2));
		assertTrue(camera.outside(m, 1, -4, -2));
		m[12] = 3;
		assertTrue(camera.outside(m, 1, -1, 0));
		m[0] = 2;
		assertFalse(camera.outside(m, 1, -1, 0));
		assertFalse(camera.outside(m, -1, -1, 0));
	}
}
