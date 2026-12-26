package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub31;
import com.jagex.game.runetek5.config.mec.MECType;
import com.jagex.game.runetek5.deob.Class133;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub11;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class MapElementOpcodes {
	private MapElementOpcodes() {
	}

	static void execute(int opcode) {
		int local157;
		int local192;
		MECType element;
		if (opcode == 6800) {
			local157 = intStack[--intStackPtr];
			element = Class4_Sub6_Sub31.aClass182_4.method4124(local157);
			if (element.aString47 == null) {
				stringStack[stringStackPtr++] = "";
				return;
			}
			stringStack[stringStackPtr++] = element.aString47;
			return;
		}
		if (opcode == 6801) {
			local157 = intStack[--intStackPtr];
			element = Class4_Sub6_Sub31.aClass182_4.method4124(local157);
			intStack[intStackPtr++] = element.anInt4930;
			return;
		}
		if (opcode == 6802) {
			local157 = intStack[--intStackPtr];
			element = Class4_Sub6_Sub31.aClass182_4.method4124(local157);
			intStack[intStackPtr++] = element.anInt4904;
			return;
		}
		if (opcode == 6803) {
			local157 = intStack[--intStackPtr];
			element = Class4_Sub6_Sub31.aClass182_4.method4124(local157);
			intStack[intStackPtr++] = element.anInt4919;
			return;
		}
		if (opcode == 6804) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			Class133 local7529 = Class4_Sub1_Sub11.aClass180_1.method4121(local192);
			if (local7529.method3350()) {
				stringStack[stringStackPtr++] = Class4_Sub6_Sub31.aClass182_4.method4124(local157).method3777(local7529.aString40, local192);
				return;
			}
			intStack[intStackPtr++] = Class4_Sub6_Sub31.aClass182_4.method4124(local157).method3779(local7529.anInt4123, local192);
			return;
		}
		throw new IllegalStateException();
	}
}
