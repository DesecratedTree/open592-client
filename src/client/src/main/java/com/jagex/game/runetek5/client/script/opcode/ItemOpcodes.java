package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.Terrain;
import com.jagex.game.runetek5.config.item.ItemType;
import com.jagex.game.runetek5.deob.Class133;
import com.jagex.game.runetek5.deob.Class149;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub11;
import com.jagex.game.runetek5.deob.Static47;
import com.jagex.game.runetek5.graphics.map.worldmap.Class4_Sub41;
import com.jagex.game.runetek5.preference.Preference;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class ItemOpcodes {
	private ItemOpcodes() {
	}

	static void execute(int opcode) {
		int local19;
		int local13;
		Class133 paramType;
		String local3888;
		if (opcode == 4200) {
			local13 = intStack[--intStackPtr];
			stringStack[stringStackPtr++] = Terrain.aClass206_3.method4703(local13).name;
			return;
		}
		ItemType local8272;
		if (opcode == 4201) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			local8272 = Terrain.aClass206_3.method4703(local13);
			if (local19 >= 1 && local19 <= 5 && local8272.aStringArray34[local19 - 1] != null) {
				stringStack[stringStackPtr++] = local8272.aStringArray34[local19 - 1];
				return;
			}
			stringStack[stringStackPtr++] = "";
			return;
		}
		if (opcode == 4202) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			local8272 = Terrain.aClass206_3.method4703(local13);
			if (local19 >= 1 && local19 <= 5 && local8272.aStringArray33[local19 - 1] != null) {
				stringStack[stringStackPtr++] = local8272.aStringArray33[local19 - 1];
				return;
			}
			stringStack[stringStackPtr++] = "";
			return;
		}
		if (opcode == 4203) {
			local13 = intStack[--intStackPtr];
			intStack[intStackPtr++] = Terrain.aClass206_3.method4703(local13).anInt6165;
			return;
		}
		if (opcode == 4204) {
			local13 = intStack[--intStackPtr];
			intStack[intStackPtr++] = Terrain.aClass206_3.method4703(local13).anInt6164 == 1 ? 1 : 0;
			return;
		}
		ItemType local8435;
		if (opcode == 4205) {
			local13 = intStack[--intStackPtr];
			local8435 = Terrain.aClass206_3.method4703(local13);
			if (local8435.anInt6175 == -1 && local8435.anInt6162 >= 0) {
				intStack[intStackPtr++] = local8435.anInt6162;
				return;
			}
			intStack[intStackPtr++] = local13;
			return;
		}
		if (opcode == 4206) {
			local13 = intStack[--intStackPtr];
			local8435 = Terrain.aClass206_3.method4703(local13);
			if (local8435.anInt6175 >= 0 && local8435.anInt6162 >= 0) {
				intStack[intStackPtr++] = local8435.anInt6162;
				return;
			}
			intStack[intStackPtr++] = local13;
			return;
		}
		if (opcode == 4207) {
			local13 = intStack[--intStackPtr];
			intStack[intStackPtr++] = Terrain.aClass206_3.method4703(local13).membersOnly ? 1 : 0;
			return;
		}
		if (opcode == 4208) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			paramType = Class4_Sub1_Sub11.aClass180_1.method4121(local19);
			if (paramType.method3350()) {
				stringStack[stringStackPtr++] = Terrain.aClass206_3.method4703(local13).method4789(paramType.aString40, local19);
				return;
			}
			intStack[intStackPtr++] = Terrain.aClass206_3.method4703(local13).method4781(local19, paramType.anInt4123);
			return;
		}
		if (opcode == 4209) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1] - 1;
			local8272 = Terrain.aClass206_3.method4703(local13);
			if (local8272.anInt6143 == local19) {
				intStack[intStackPtr++] = local8272.anInt6160;
				return;
			}
			if (local8272.anInt6184 == local19) {
				intStack[intStackPtr++] = local8272.anInt6126;
				return;
			}
			intStack[intStackPtr++] = -1;
			return;
		}
		if (opcode == 4210) {
			local3888 = stringStack[--stringStackPtr];
			local19 = intStack[--intStackPtr];
			Class149.method3561(local3888, local19 == 1);
			intStack[intStackPtr++] = Class4_Sub41.anInt6702;
			return;
		}
		if (opcode == 4211) {
			if (Preference.aShortArray66 != null && Static47.anInt809 < Class4_Sub41.anInt6702) {
				intStack[intStackPtr++] = Preference.aShortArray66[Static47.anInt809++] & 0xFFFF;
				return;
			}
			intStack[intStackPtr++] = -1;
			return;
		}
		if (opcode == 4212) {
			Static47.anInt809 = 0;
			return;
		}
		throw new IllegalStateException();
	}
}
