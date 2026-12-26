package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.script.ScriptBasType;
import com.jagex.game.runetek5.config.bas.BasType;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub26;
import com.jagex.game.runetek5.deob.Class133;
import com.jagex.game.runetek5.deob.Class196;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub11;
import com.jagex.game.runetek5.graphics.texture.water.Static267;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class DefinitionOpcodes {
	private DefinitionOpcodes() {
	}

	static void npc(int opcode) {
		int paramId;
		int definitionId;
		Class133 paramType;
		if (opcode == 4300) {
			intStackPtr -= 2;
			definitionId = intStack[intStackPtr];
			paramId = intStack[intStackPtr + 1];
			paramType = Class4_Sub1_Sub11.aClass180_1.method4121(paramId);
			if (paramType.method3350()) {
				stringStack[stringStackPtr++] = Class196.aClass240_1.method5229(definitionId).method5579(paramType.aString40, paramId);
				return;
			}
			intStack[intStackPtr++] = Class196.aClass240_1.method5229(definitionId).method5582(paramType.anInt4123, paramId);
			return;
		}
		throw new IllegalStateException();
	}

	static void location(int opcode) {
		int paramId;
		int definitionId;
		Class133 paramType;
		if (opcode == 4400) {
			intStackPtr -= 2;
			definitionId = intStack[intStackPtr];
			paramId = intStack[intStackPtr + 1];
			paramType = Class4_Sub1_Sub11.aClass180_1.method4121(paramId);
			if (paramType.method3350()) {
				stringStack[stringStackPtr++] = Static267.aClass262_2.method5560(definitionId).method4597(paramType.aString40, paramId);
				return;
			}
			intStack[intStackPtr++] = Static267.aClass262_2.method5560(definitionId).method4585(paramId, paramType.anInt4123);
			return;
		}
		throw new IllegalStateException();
	}

	static void struct(int opcode) {
		int paramId;
		int definitionId;
		Class133 paramType;
		if (opcode == 4500) {
			intStackPtr -= 2;
			definitionId = intStack[intStackPtr];
			paramId = intStack[intStackPtr + 1];
			paramType = Class4_Sub1_Sub11.aClass180_1.method4121(paramId);
			if (paramType.method3350()) {
				stringStack[stringStackPtr++] = Class4_Sub6_Sub26.aClass72_1.method1988(definitionId).getStringParam(paramType.aString40, paramId);
				return;
			}
			intStack[intStackPtr++] = Class4_Sub6_Sub26.aClass72_1.method1988(definitionId).getParam(paramType.anInt4123, paramId);
			return;
		}
		throw new IllegalStateException();
	}

	static void animation(int opcode) {
		if (opcode != 4600) {
			throw new IllegalStateException();
		}
		int definitionId = intStack[--intStackPtr];
		BasType type = Class133.aClass249_1.method5325(definitionId);
		intStack[intStackPtr++] = ScriptBasType.walkAnimation(type);
	}
}
