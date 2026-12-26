package com.jagex.game.runetek5.client.script;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScriptArithmeticTest {

	@Test
	void arithmeticAndBitwiseOpcodesUseLeftThenRightOrder() {
		assertEquals(7, ScriptArithmetic.binary(4000, 5, 2));
		assertEquals(3, ScriptArithmetic.binary(4001, 5, 2));
		assertEquals(10, ScriptArithmetic.binary(4002, 5, 2));
		assertEquals(2, ScriptArithmetic.binary(4003, 5, 2));
		assertEquals(10, ScriptArithmetic.binary(4007, 10, 0));
		assertEquals(15, ScriptArithmetic.binary(4007, 10, 50));
		assertEquals(8, ScriptArithmetic.binary(4008, 0, 3));
		assertEquals(7, ScriptArithmetic.binary(4009, 15, 3));
		assertEquals(1, ScriptArithmetic.binary(4010, 8, 3));
		assertEquals(0, ScriptArithmetic.binary(4010, 7, 3));
		assertEquals(1, ScriptArithmetic.binary(4011, 5, 2));
		assertEquals(8, ScriptArithmetic.binary(4012, 2, 3));
		assertEquals(0, ScriptArithmetic.binary(4012, 0, 3));
		assertEquals(2, ScriptArithmetic.binary(4013, 4, 2));
		assertEquals(0, ScriptArithmetic.binary(4013, 0, 2));
		assertEquals(Integer.MAX_VALUE, ScriptArithmetic.binary(4013, 4, 0));
		assertEquals(4, ScriptArithmetic.binary(4014, 6, 5));
		assertEquals(7, ScriptArithmetic.binary(4015, 6, 1));
		assertEquals(2, ScriptArithmetic.binary(4016, 5, 2));
		assertEquals(5, ScriptArithmetic.binary(4017, 5, 2));
		assertThrows(IllegalArgumentException.class, () -> ScriptArithmetic.binary(4099, 1, 1));
	}

	@Test
	void scaleAndInterpolateUseLongIntermediateAndFiveOperands() {
		assertEquals(1500000, ScriptArithmetic.scale(15000, 10, 1000));
		assertEquals(15, ScriptArithmetic.interpolate(10, 20, 2, 12, 7));
		assertEquals(10, ScriptArithmetic.interpolate(10, 20, 2, 12, 2));
	}

	@Test
	void randomStaysBelowTheRequestedBound() {
		for (int i = 0; i < 100; i++) {
			int exclusive = ScriptArithmetic.random(1);
			assertEquals(0, exclusive);
			int inclusive = ScriptArithmetic.randomInclusive(1);
			assertTrue(inclusive >= 0 && inclusive <= 1);
		}
	}
}
