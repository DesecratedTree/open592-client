package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.config.bas.BasType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScriptBasTypeTest {

	@Test
	void walkAnimationFallsBackToTheSingleAnimation() {
		BasType type = new BasType();
		type.anInt4661 = 42;
		assertEquals(42, ScriptBasType.walkAnimation(type));
		type.anIntArray304 = new int[0];
		type.anIntArray305 = new int[0];
		assertEquals(42, ScriptBasType.walkAnimation(type));
	}

	@Test
	void walkAnimationPicksTheMostFrequentWalkAnimation() {
		BasType type = new BasType();
		type.anInt4661 = 99;
		type.anIntArray304 = new int[] { 10, 20, 30 };
		type.anIntArray305 = new int[] { 5, 9, 3 };
		assertEquals(20, ScriptBasType.walkAnimation(type));
	}

	@Test
	void walkAnimationKeepsTheFirstEntryOnATie() {
		BasType type = new BasType();
		type.anInt4661 = 99;
		type.anIntArray304 = new int[] { 10, 20, 30 };
		type.anIntArray305 = new int[] { 1, 9, 9 };
		assertEquals(20, ScriptBasType.walkAnimation(type));
		type.anIntArray305 = new int[] { 9, 9, 9 };
		assertEquals(10, ScriptBasType.walkAnimation(type));
	}
}
