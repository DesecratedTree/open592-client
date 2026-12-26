package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.client.input.keyboard.KeyState;
import com.jagex.game.runetek5.deob.Class244;

/** Pure modifier key status helpers for opcodes 5100–5102. */
public final class ScriptKeyboard {

	public static final int ALT = 81;
	public static final int CONTROL = 82;
	public static final int SHIFT = 86;

	private ScriptKeyboard() {
	}

	public static int isHeld(int jagexKeycode) {
		return KeyState.isHeld(jagexKeycode) ? 1 : 0;
	}

	public static int isHeld(Class244 keys, int jagexKeycode) {
		return keys.isKeyHeld(jagexKeycode) ? 1 : 0;
	}
}
