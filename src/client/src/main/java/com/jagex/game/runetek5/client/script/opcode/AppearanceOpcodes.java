package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.scene.SceneEntities;
import com.jagex.game.runetek5.cache.node.lru.LRUCache;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.deob.Class111;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class AppearanceOpcodes {
	private AppearanceOpcodes() {
	}

	static void execute(int opcode) {
		int local25;
		int local19;
		int local13;
		int local353;
		boolean local412;
		if (opcode == 403) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			for (local25 = 0; local25 < LRUCache.anIntArray158.length; local25++) {
				if (LRUCache.anIntArray158[local25] == local13) {
					SceneEntities.localPlayer().playerModel.method832(local19, MaterialType.aClass109_2, local25);
					return;
				}
			}
			for (local353 = 0; local353 < Class111.anIntArray218.length; local353++) {
				if (Class111.anIntArray218[local353] == local13) {
					SceneEntities.localPlayer().playerModel.method832(local19, MaterialType.aClass109_2, local353);
					return;
				}
			}
			return;
		}
		if (opcode == 404) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			SceneEntities.localPlayer().playerModel.method838(local13, local19);
			return;
		}
		if (opcode == 410) {
			local412 = intStack[--intStackPtr] != 0;
			SceneEntities.localPlayer().playerModel.method831(local412);
			return;
		}
		throw new IllegalStateException();
	}
}
