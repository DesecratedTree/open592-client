package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.cycle.GameState;
import com.jagex.game.runetek5.cache.node.StringNode;
import com.jagex.game.runetek5.client.script.ScriptLogin;
import com.jagex.game.runetek5.config.item.ItemType;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub7;
import com.jagex.game.runetek5.config.npctype.NPCTypeList;
import com.jagex.game.runetek5.deob.CacheableNodeByteArray;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class145_Sub1;
import com.jagex.game.runetek5.deob.Class177;
import com.jagex.game.runetek5.deob.Class183;
import com.jagex.game.runetek5.deob.Class99_Sub1;
import com.jagex.game.runetek5.deob.RuntimeException_Sub1;
import com.jagex.game.runetek5.deob.Static179;
import com.jagex.game.runetek5.deob.Static347;
import com.jagex.game.runetek5.entity.pathingentity.EasedAngle;
import com.jagex.game.runetek5.graphics.texture.Class27_Sub4;
import com.jagex.game.runetek5.vardomain.PlayerVarDomain;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class LoginOpcodes {
	private LoginOpcodes() {
	}

	static void execute(int opcode) {
		int local157;
		int local89;
		String local75;
		String local81;
		if (opcode == 5600) {
			stringStackPtr -= 2;
			local75 = stringStack[stringStackPtr];
			local81 = stringStack[stringStackPtr + 1];
			local89 = intStack[--intStackPtr];
			if (ScriptLogin.allowsScreen(GameState.current(), NPCTypeList.anInt6682, CacheableNodeByteArray.anInt4506, ItemType.anInt6183, EasedAngle.anInt862)) {
				Class145_Sub1.method5618(local75, local89, local81);
			}
			return;
		}
		if (opcode == 5601) {
			Class183.method4146();
			return;
		}
		if (opcode == 5602) {
			if (CacheableNodeByteArray.anInt4506 == 0) {
				StringNode.anInt5302 = -2;
			}
			return;
		}
		if (opcode == 5603) {
			intStackPtr -= 4;
			if (ScriptLogin.allowsScreen(GameState.current(), NPCTypeList.anInt6682, CacheableNodeByteArray.anInt4506, ItemType.anInt6183, EasedAngle.anInt862)) {
				Class99_Sub1.method3233(intStack[intStackPtr + 1], intStack[intStackPtr], intStack[intStackPtr + 2], intStack[intStackPtr + 3]);
			}
			return;
		}
		if (opcode == 5604) {
			stringStackPtr--;
			if (ScriptLogin.allowsScreen(GameState.current(), NPCTypeList.anInt6682, CacheableNodeByteArray.anInt4506, ItemType.anInt6183, EasedAngle.anInt862)) {
				Class27_Sub4.method3942(Class4_Sub6_Sub7.method1684(stringStack[stringStackPtr]));
			}
			return;
		}
		if (opcode == 5605) {
			stringStackPtr -= 3;
			intStackPtr -= 7;
			if (ScriptLogin.allowsScreen(GameState.current(), NPCTypeList.anInt6682, CacheableNodeByteArray.anInt4506, ItemType.anInt6183, EasedAngle.anInt862)) {
				Static179.method2848(intStack[intStackPtr + 1], intStack[intStackPtr + 5] == 1, stringStack[stringStackPtr + 1], intStack[intStackPtr + 6] == 1, intStack[intStackPtr + 4] == 1, intStack[intStackPtr + 2], intStack[intStackPtr + 3], Class4_Sub6_Sub7.method1684(stringStack[stringStackPtr]), stringStack[stringStackPtr + 2], intStack[intStackPtr]);
			}
			return;
		}
		if (opcode == 5606) {
			if (ItemType.anInt6183 == 0) {
				RuntimeException_Sub1.anInt4623 = -2;
			}
			return;
		}
		if (opcode == 5607) {
			intStack[intStackPtr++] = StringNode.anInt5302;
			return;
		}
		if (opcode == 5608) {
			intStack[intStackPtr++] = PlayerVarDomain.anInt3398;
			return;
		}
		if (opcode == 5609) {
			intStack[intStackPtr++] = RuntimeException_Sub1.anInt4623;
			return;
		}
		if (opcode == 5610) {
			for (local157 = 0; local157 < 5; local157++) {
				stringStack[stringStackPtr++] = Class126.aStringArray16.length > local157 ? Static347.method4680(Class126.aStringArray16[local157]) : "";
			}
			Class126.aStringArray16 = null;
			return;
		}
		if (opcode == 5611) {
			intStack[intStackPtr++] = Class177.anInt5328;
			return;
		}
		throw new IllegalStateException();
	}
}
