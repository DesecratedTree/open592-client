package com.jagex.game.runetek5.client.frame;

import java.awt.Rectangle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RedrawManagerTest {

	@Test
	void partialRefreshConsumesOnlyActiveRectanglesInOrder() {
		boolean[] dirty = { true, false, true, true };
		Rectangle[] source = { new Rectangle(), null, new Rectangle(), null };
		Rectangle[] target = new Rectangle[2];
		assertEquals(2, RedrawManager.collectDirty(dirty, source, target, 3));
		assertSame(source[0], target[0]);
		assertSame(source[2], target[1]);
		assertArrayEquals(new boolean[] { false, false, false, true }, dirty);
		assertEquals(0, RedrawManager.collectDirty(dirty, source, target, 3));
	}

	@Test
	void resizeWaitsUntilAfterNonzeroDeadline() {
		assertFalse(DisplayManager.resizeDue(0, 500));
		assertFalse(DisplayManager.resizeDue(500, 500));
		assertTrue(DisplayManager.resizeDue(500, 501));
	}

	@Test
	void legacyCpuDelaysAreIndependentOfFrameCap() {
		int[] expected = { 15, 10, 5, 2, 0 };
		for (int i = 0; i < expected.length; i++) {
			assertEquals(expected[i], FrameRenderer.cpuDelayMillis(i));
		}
		assertEquals(0, FrameRenderer.cpuDelayMillis(-1));
	}
}
