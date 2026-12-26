package com.jagex.game.runetek5.client.input.keyboard;

import static org.junit.jupiter.api.Assertions.assertFalse;

import com.jagex.game.runetek5.deob.Class244;
import com.jagex.game.runetek5.deob.Static384;
import org.junit.jupiter.api.Test;

class KeyStateTest {
	@Test
	void detachedKeyboardHasNoModifiers() {
		Class244 previous = Static384.aClass244_1;
		try {
			Static384.aClass244_1 = null;
			for (int key : new int[] {81, 82, 86}) {
				assertFalse(KeyState.isHeld(key));
			}
		} finally {
			Static384.aClass244_1 = previous;
		}
	}
}
