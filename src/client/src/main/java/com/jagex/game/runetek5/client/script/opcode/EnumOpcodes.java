package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.cache.node.PingRequest;
import com.jagex.game.runetek5.config.enumtype.EnumType;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class EnumOpcodes {
	private EnumOpcodes() {
	}

	static void execute(int opcode) {
		int local25;
		int local19;
		int local13;
		int local353;
		String local1101;
		EnumType enumType;
		if (opcode == 3400) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			enumType = PingRequest.aClass158_1.method3790(local13);
			stringStack[stringStackPtr++] = enumType.getString(local19);
			return;
		}
		if (opcode == 3408) {
			intStackPtr -= 4;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			local25 = intStack[intStackPtr + 2];
			local353 = intStack[intStackPtr + 3];
			EnumType local5276 = PingRequest.aClass158_1.method3790(local25);
			if (local5276.keyType == local13 && local5276.valueType == local19) {
				if (local19 == 115) {
					stringStack[stringStackPtr++] = local5276.getString(local353);
					return;
				}
				intStack[intStackPtr++] = local5276.getInt(local353);
				return;
			}
			throw new RuntimeException("C3408-1");
		}
		if (opcode == 3409) {
			intStackPtr -= 3;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			local25 = intStack[intStackPtr + 2];
			if (local19 == -1) {
				throw new RuntimeException("C3409-2");
			}
			EnumType local5352 = PingRequest.aClass158_1.method3790(local19);
			if (local5352.valueType != local13) {
				throw new RuntimeException("C3409-1");
			}
			intStack[intStackPtr++] = local5352.hasOutput(local25) ? 1 : 0;
			return;
		}
		if (opcode == 3410) {
			local13 = intStack[--intStackPtr];
			local1101 = stringStack[--stringStackPtr];
			if (local13 == -1) {
				throw new RuntimeException("C3410-2");
			}
			enumType = PingRequest.aClass158_1.method3790(local13);
			if (enumType.valueType != 's') {
				throw new RuntimeException("C3410-1");
			}
			intStack[intStackPtr++] = enumType.hasOutputString(local1101) ? 1 : 0;
			return;
		}
		if (opcode == 3411) {
			local13 = intStack[--intStackPtr];
			EnumType local5450 = PingRequest.aClass158_1.method3790(local13);
			intStack[intStackPtr++] = local5450.aClass102_32.method2698();
			return;
		}
		throw new IllegalStateException();
	}
}
