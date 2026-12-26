package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub38;
import com.jagex.game.runetek5.deob.Huffman;
import com.jagex.game.runetek5.deob.Static411;
import com.jagex.game.runetek5.scene.tile.Class164;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class SoundOpcodes {
	private SoundOpcodes() {
	}

	static void execute(int opcode) {
		if (opcode == 3200) {
			intStackPtr -= 3;
			Huffman.method2934(intStack[intStackPtr], intStack[intStackPtr + 1], 255, intStack[intStackPtr + 2]);
			return;
		}
		if (opcode == 3201) {
			Class4_Sub6_Sub38.method5456(intStack[--intStackPtr], 50, 255);
			return;
		}
		if (opcode == 3202) {
			intStackPtr -= 2;
			Static411.method5274(255, intStack[intStackPtr + 1], intStack[intStackPtr]);
			return;
		}
		if (opcode == 3203) {
			intStackPtr -= 4;
			Huffman.method2934(intStack[intStackPtr], intStack[intStackPtr + 1], intStack[intStackPtr + 3], intStack[intStackPtr + 2]);
			return;
		}
		if (opcode == 3204) {
			intStackPtr -= 3;
			Class4_Sub6_Sub38.method5456(intStack[intStackPtr], intStack[intStackPtr + 2], intStack[intStackPtr + 1]);
			return;
		}
		if (opcode == 3205) {
			intStackPtr -= 3;
			Static411.method5274(intStack[intStackPtr + 2], intStack[intStackPtr + 1], intStack[intStackPtr]);
			return;
		}
		if (opcode == 3206) {
			intStackPtr -= 4;
			Class164.method3912(intStack[intStackPtr + 1], intStack[intStackPtr + 2], intStack[intStackPtr], intStack[intStackPtr + 3]);
			return;
		}
		throw new IllegalStateException();
	}
}
