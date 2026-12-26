package com.jagex.game.runetek5.client.frame;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ViewportLayoutTest {

	@Test
	void heightWeightClampsToInterpolationRange() {
		assertEquals(0, ViewportLayout.heightWeight(1));
		assertEquals(0, ViewportLayout.heightWeight(334));
		assertEquals(50, ViewportLayout.heightWeight(384));
		assertEquals(100, ViewportLayout.heightWeight(434));
		assertEquals(100, ViewportLayout.heightWeight(1080));
	}
}
