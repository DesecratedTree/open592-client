package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.cycle.GameState;
import com.jagex.game.runetek5.Skybox;
import com.jagex.game.runetek5.client.script.ScriptLogin;
import com.jagex.game.runetek5.config.item.ItemType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpPerlinNoise;
import com.jagex.game.runetek5.config.npctype.NPCTypeList;
import com.jagex.game.runetek5.deob.CacheableNodeByteArray;
import com.jagex.game.runetek5.deob.Class105;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class4_Sub18;
import com.jagex.game.runetek5.deob.Static281;
import com.jagex.game.runetek5.graphics.loginscreen.Class10;
import com.jagex.game.runetek5.graphics.loginscreen.Class78_Sub1;
import com.jagex.game.runetek5.scene.Class28;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class WorldListOpcodes {
	private WorldListOpcodes() {
	}

	static void execute(int opcode) {
		int local157;
		boolean local1313;
		int local89;
		boolean local1965;
		if (opcode == 6500) {
			if (GameState.current() == GameState.LOGIN_SCREEN && NPCTypeList.anInt6682 == 0 && CacheableNodeByteArray.anInt4506 == 0 && ItemType.anInt6183 == 0) {
				intStack[intStackPtr++] = Class4_Sub18.method2035() == -1 ? 0 : 1;
				return;
			}
			intStack[intStackPtr++] = 1;
			return;
		}
		Class10 world;
		Class78_Sub1 worldEntry;
		if (opcode == 6501) {
			worldEntry = Skybox.method5250();
			if (worldEntry != null) {
				intStack[intStackPtr++] = worldEntry.anInt3881;
				intStack[intStackPtr++] = worldEntry.anInt3874;
				stringStack[stringStackPtr++] = worldEntry.aString37;
				world = worldEntry.method3175();
				intStack[intStackPtr++] = world.anInt169;
				stringStack[stringStackPtr++] = world.aString3;
				intStack[intStackPtr++] = worldEntry.anInt3878;
				intStack[intStackPtr++] = worldEntry.anInt3887;
				return;
			}
			intStack[intStackPtr++] = -1;
			intStack[intStackPtr++] = 0;
			stringStack[stringStackPtr++] = "";
			intStack[intStackPtr++] = 0;
			stringStack[stringStackPtr++] = "";
			intStack[intStackPtr++] = 0;
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 6502) {
			worldEntry = Static281.method3960();
			if (worldEntry != null) {
				intStack[intStackPtr++] = worldEntry.anInt3881;
				intStack[intStackPtr++] = worldEntry.anInt3874;
				stringStack[stringStackPtr++] = worldEntry.aString37;
				world = worldEntry.method3175();
				intStack[intStackPtr++] = world.anInt169;
				stringStack[stringStackPtr++] = world.aString3;
				intStack[intStackPtr++] = worldEntry.anInt3878;
				intStack[intStackPtr++] = worldEntry.anInt3887;
				return;
			}
			intStack[intStackPtr++] = -1;
			intStack[intStackPtr++] = 0;
			stringStack[stringStackPtr++] = "";
			intStack[intStackPtr++] = 0;
			stringStack[stringStackPtr++] = "";
			intStack[intStackPtr++] = 0;
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 6503) {
			local157 = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptLogin.allowsScreen(GameState.current(), NPCTypeList.anInt6682, CacheableNodeByteArray.anInt4506, ItemType.anInt6183) && Class105.method5279(local157) ? 1 : 0;
			return;
		}
		if (opcode == 6504) {
			TextureOpBrightness.aClass50_Sub1_1.anInt3428 = intStack[--intStackPtr];
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			return;
		}
		if (opcode == 6505) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.anInt3428;
			return;
		}
		if (opcode == 6506) {
			local157 = intStack[--intStackPtr];
			Class78_Sub1 local6504 = Class126.method3192(local157);
			if (local6504 != null) {
				intStack[intStackPtr++] = local6504.anInt3874;
				stringStack[stringStackPtr++] = local6504.aString37;
				Class10 local6528 = local6504.method3175();
				intStack[intStackPtr++] = local6528.anInt169;
				stringStack[stringStackPtr++] = local6528.aString3;
				intStack[intStackPtr++] = local6504.anInt3878;
				intStack[intStackPtr++] = local6504.anInt3887;
				return;
			}
			intStack[intStackPtr++] = -1;
			stringStack[stringStackPtr++] = "";
			intStack[intStackPtr++] = 0;
			stringStack[stringStackPtr++] = "";
			intStack[intStackPtr++] = 0;
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 6507) {
			intStackPtr -= 4;
			local157 = intStack[intStackPtr];
			local1313 = intStack[intStackPtr + 1] == 1;
			local89 = intStack[intStackPtr + 2];
			local1965 = intStack[intStackPtr + 3] == 1;
			Class28.method669(local157, local1313, local89, local1965);
			return;
		}
		if (opcode == 6508) {
			TextureOpPerlinNoise.method2288();
			return;
		}
		if (opcode == 6509) {
			if (!ScriptLogin.isLoginScreen(GameState.current())) {
				return;
			}
			Class10.aBoolean18 = intStack[--intStackPtr] == 1;
			return;
		}
		throw new IllegalStateException();
	}
}
