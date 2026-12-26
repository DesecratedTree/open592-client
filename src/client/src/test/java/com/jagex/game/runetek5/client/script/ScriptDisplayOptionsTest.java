package com.jagex.game.runetek5.client.script;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScriptDisplayOptionsTest {

	@Test
	void clampLimitsValuesToRange() {
		assertEquals(1, ScriptDisplayOptions.clamp(-5, 1, 4));
		assertEquals(1, ScriptDisplayOptions.clamp(1, 1, 4));
		assertEquals(3, ScriptDisplayOptions.clamp(3, 1, 4));
		assertEquals(4, ScriptDisplayOptions.clamp(4, 1, 4));
		assertEquals(4, ScriptDisplayOptions.clamp(9, 1, 4));
		assertEquals(0, ScriptDisplayOptions.clamp(-1, 0, 127));
		assertEquals(127, ScriptDisplayOptions.clamp(128, 0, 127));
	}

	@Test
	void inRangeOrDefaultRejectsValuesOutsideRange() {
		assertEquals(0, ScriptDisplayOptions.inRangeOrDefault(-1, 0, 2, 0));
		assertEquals(0, ScriptDisplayOptions.inRangeOrDefault(0, 0, 2, 0));
		assertEquals(2, ScriptDisplayOptions.inRangeOrDefault(2, 0, 2, 0));
		assertEquals(0, ScriptDisplayOptions.inRangeOrDefault(3, 0, 2, 0));
		assertEquals(2, ScriptDisplayOptions.inRangeOrDefault(-1, 0, 3, 2));
		assertEquals(1, ScriptDisplayOptions.inRangeOrDefault(1, 0, 3, 2));
		assertEquals(3, ScriptDisplayOptions.inRangeOrDefault(3, 0, 3, 2));
		assertEquals(2, ScriptDisplayOptions.inRangeOrDefault(4, 0, 3, 2));
		assertEquals(2, ScriptDisplayOptions.inRangeOrDefault(5, 0, 4, 2));
		assertEquals(0, ScriptDisplayOptions.inRangeOrDefault(2, 0, 1, 0));
	}

	@Test
	void isTrueAcceptsOnlyOne() {
		assertTrue(ScriptDisplayOptions.isTrue(1));
		assertFalse(ScriptDisplayOptions.isTrue(0));
		assertFalse(ScriptDisplayOptions.isTrue(2));
		assertFalse(ScriptDisplayOptions.isTrue(-1));
	}

	@Test
	void isNonZeroAcceptsAnySetValue() {
		assertFalse(ScriptDisplayOptions.isNonZero(0));
		assertTrue(ScriptDisplayOptions.isNonZero(1));
		assertTrue(ScriptDisplayOptions.isNonZero(2));
		assertTrue(ScriptDisplayOptions.isNonZero(-1));
	}
}
