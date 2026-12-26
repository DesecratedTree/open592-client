package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.script.ScriptArithmetic;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class ArithmeticOpcodes {
	private ArithmeticOpcodes() {
	}

	static void execute(int opcode) {
		if (opcode == 4004 || opcode == 4005) {
			int bound = intStack[--intStackPtr];
			intStack[intStackPtr++] = opcode == 4004 ? ScriptArithmetic.random(bound) : ScriptArithmetic.randomInclusive(bound);
			return;
		}
		if (opcode == 4006) {
			intStackPtr -= 5;
			int a = intStack[intStackPtr];
			int b = intStack[intStackPtr + 1];
			int c = intStack[intStackPtr + 2];
			int d = intStack[intStackPtr + 3];
			int f = intStack[intStackPtr + 4];
			intStack[intStackPtr++] = ScriptArithmetic.interpolate(a, b, c, d, f);
			return;
		}
		if (opcode == 4018) {
			intStackPtr -= 3;
			int value = intStack[intStackPtr];
			int divisor = intStack[intStackPtr + 1];
			int scale = intStack[intStackPtr + 2];
			intStack[intStackPtr++] = ScriptArithmetic.scale(value, divisor, scale);
			return;
		}
		if (opcode >= 4000 && opcode <= 4017) {
			intStackPtr -= 2;
			int left = intStack[intStackPtr];
			int right = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = ScriptArithmetic.binary(opcode, left, right);
			return;
		}
		throw new IllegalStateException();
	}
}
