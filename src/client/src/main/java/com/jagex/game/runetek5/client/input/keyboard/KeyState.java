package com.jagex.game.runetek5.client.input.keyboard;

import com.jagex.game.runetek5.deob.Class244;
import com.jagex.game.runetek5.deob.Static384;

/** Reads the current keyboard without polling it or retaining a detached device. */
public final class KeyState {
	private KeyState() {
	}

	public static boolean isHeld(int jagexKeycode) {
		Class244 keyboard = Static384.aClass244_1;
		return keyboard != null && keyboard.isKeyHeld(jagexKeycode);
	}
}
