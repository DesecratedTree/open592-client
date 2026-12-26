package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.script.ScriptKeyboard;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class KeyboardOpcodes {
	private KeyboardOpcodes() {
	}

	static void execute(int opcode) {
		if (opcode == 5100) {
			intStack[intStackPtr++] = ScriptKeyboard.isHeld(ScriptKeyboard.SHIFT);
			return;
		}
		if (opcode == 5101) {
			intStack[intStackPtr++] = ScriptKeyboard.isHeld(ScriptKeyboard.CONTROL);
			return;
		}
		if (opcode == 5102) {
			intStack[intStackPtr++] = ScriptKeyboard.isHeld(ScriptKeyboard.ALT);
			return;
		}
		throw new IllegalStateException();
	}
}
