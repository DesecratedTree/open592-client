package com.jagex.game.runetek5.client.features;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DebugOverlayTest {

	@Test
	void warningStartsAbove64MiBAndKeepsEachDisplaysAlpha() {
		assertEquals(16776960, DebugOverlay.memoryColor(65536, 0));
		assertEquals(16711680, DebugOverlay.memoryColor(65537, 0));
		assertEquals(-256, DebugOverlay.memoryColor(65536, 0xFF000000));
		assertEquals(-65536, DebugOverlay.memoryColor(65537, 0xFF000000));
	}
}
