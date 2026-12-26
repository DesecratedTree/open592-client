package com.jagex.game.runetek5.graphics;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GraphicsModeTest {

	@Test
	void highAndStandardDetailAreAccelerated() {
		assertTrue(GraphicsMode.accelerated(GraphicsMode.HIGH_DETAIL));
		assertTrue(GraphicsMode.accelerated(GraphicsMode.STANDARD_DETAIL));
	}

	@Test
	void safeAndUnknownModesAreSoftware() {
		assertFalse(GraphicsMode.accelerated(GraphicsMode.SAFE));
		assertFalse(GraphicsMode.accelerated(3));
		assertFalse(GraphicsMode.accelerated(-1));
	}
}
