package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.script.ScriptWorldMap;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.deob.Class120;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class269;
import com.jagex.game.runetek5.entity.EntityNode;
import com.jagex.game.runetek5.graphics.texture.water.BillowNoiseGenerator;
import com.jagex.game.runetek5.scene.Class103;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class DisplayOpcodes {
	private DisplayOpcodes() {
	}

	static void execute(int opcode) {
		int local157;
		int local192;
		if (opcode == 5300) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			Class120.method4107(3, local192, local157, false);
			intStack[intStackPtr++] = BillowNoiseGenerator.aFrame3 == null ? 0 : 1;
			return;
		}
		if (opcode == 5301) {
			if (BillowNoiseGenerator.aFrame3 != null) {
				Class120.method4107(TextureOpBrightness.aClass50_Sub1_1.anInt3447, -1, -1, false);
			}
			return;
		}
		if (opcode == 5302) {
			intStack[intStackPtr++] = ScriptWorldMap.markerCount(EntityNode.method5675());
			return;
		}
		if (opcode == 5303) {
			local157 = intStack[--intStackPtr];
			Class103[] local2793 = EntityNode.method5675();
			intStack[intStackPtr++] = ScriptWorldMap.markerX(local2793, local157);
			intStack[intStackPtr++] = ScriptWorldMap.markerY(local2793, local157);
			return;
		}
		if (opcode == 5305) {
			local157 = TextureOpBrightness.aClass50_Sub1_1.anInt3431;
			local192 = TextureOpBrightness.aClass50_Sub1_1.anInt3450;
			intStack[intStackPtr++] = ScriptWorldMap.findMarker(EntityNode.method5675(), local157, local192);
			return;
		}
		if (opcode == 5306) {
			intStack[intStackPtr++] = Class269.method5664();
			return;
		}
		if (opcode == 5307) {
			local157 = intStack[--intStackPtr];
			if (ScriptWorldMap.isValidMapMode(local157)) {
				Class120.method4107(local157, -1, -1, false);
			}
			return;
		}
		if (opcode == 5308) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.anInt3447;
			return;
		}
		if (opcode == 5309) {
			local157 = intStack[--intStackPtr];
			if (ScriptWorldMap.isValidMapMode(local157)) {
				TextureOpBrightness.aClass50_Sub1_1.anInt3447 = local157;
				TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			}
			return;
		}
		throw new IllegalStateException();
	}
}
