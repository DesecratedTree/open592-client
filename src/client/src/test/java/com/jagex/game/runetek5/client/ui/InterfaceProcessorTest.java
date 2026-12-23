package com.jagex.game.runetek5.client.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InterfaceProcessorTest {

	@Test
	void hitTestingExcludesRightAndBottomEdges() {
		assertTrue(InterfaceProcessor.contains(10, 20, 10, 20, 30, 40));
		assertTrue(InterfaceProcessor.contains(29, 39, 10, 20, 30, 40));
		assertFalse(InterfaceProcessor.contains(30, 39, 10, 20, 30, 40));
		assertFalse(InterfaceProcessor.contains(29, 40, 10, 20, 30, 40));
		assertFalse(InterfaceProcessor.contains(10, 20, 10, 20, 10, 40));
	}

	@Test
	void zeroDelayKeysWaitForRelease() {
		assertEquals(Integer.MAX_VALUE, InterfaceKeys.nextCycle(120, 0));
		assertEquals(125, InterfaceKeys.nextCycle(120, 5));
	}
}
