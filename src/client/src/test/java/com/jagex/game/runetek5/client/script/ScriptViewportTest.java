package com.jagex.game.runetek5.client.script;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScriptViewportTest {

	@Test
	void positiveOrDefaultReplacesZeroNegativeAndWrappedValues() {
		assertEquals(256, ScriptViewport.positiveOrDefault(0, 256));
		assertEquals(256, ScriptViewport.positiveOrDefault(-5, 256));
		assertEquals(100, ScriptViewport.positiveOrDefault(100, 256));
		assertEquals(256, ScriptViewport.positiveOrDefault(40000, 256));
		assertEquals(1, ScriptViewport.positiveOrDefault(65537, 256));
	}

	@Test
	void orderedOrMaxUsesMaximumForInvalidAndMinimumForLowValues() {
		assertEquals(32767, ScriptViewport.orderedOrMax(0, 1));
		assertEquals(32767, ScriptViewport.orderedOrMax(-10, 1));
		assertEquals(256, ScriptViewport.orderedOrMax(100, 256));
		assertEquals(256, ScriptViewport.orderedOrMax(256, 256));
		assertEquals(300, ScriptViewport.orderedOrMax(300, 256));
		assertEquals(32767, ScriptViewport.orderedOrMax(40000, 1));
		assertEquals(256, ScriptViewport.orderedOrMax(65537, 256));
	}
}
