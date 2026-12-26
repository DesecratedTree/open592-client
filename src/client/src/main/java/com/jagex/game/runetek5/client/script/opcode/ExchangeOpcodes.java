package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.script.ScriptScene;
import com.jagex.game.runetek5.scene.Class243;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class ExchangeOpcodes {
	private ExchangeOpcodes() {
	}

	static void execute(int opcode) {
		if (opcode == 3903 || opcode >= 3904 && opcode <= 3908 || opcode >= 3910 && opcode <= 3913) {
			int elementIndex = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptScene.query(Class243.aClass28Array1[elementIndex], opcode);
			return;
		}
		throw new IllegalStateException();
	}
}
