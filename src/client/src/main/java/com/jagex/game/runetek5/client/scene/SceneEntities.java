package com.jagex.game.runetek5.client.scene;

import java.util.function.ObjIntConsumer;

import com.jagex.game.runetek5.deob.Class93;
import com.jagex.game.runetek5.deob.Static1;
import com.jagex.game.runetek5.entity.NPCEntity;
import com.jagex.game.runetek5.entity.PlayerEntity;
import com.jagex.game.runetek5.graphics.texture.water.Static267;

/** Game-thread lookups. Entity references are live and may change on the next update. */
public final class SceneEntities {
	private SceneEntities() {
	}

	public static PlayerEntity localPlayer() {
		return Static1.aClass16_Sub1_Sub5_Sub1_1;
	}

	public static PlayerEntity player(int slot) {
		PlayerEntity[] players = Static267.aClass16_Sub1_Sub5_Sub1Array1;
		return slot < 0 || slot >= players.length ? null : players[slot];
	}

	public static NPCEntity npc(int slot) {
		NPCEntity[] npcs = Class93.aClass16_Sub1_Sub5_Sub2Array1;
		return slot < 0 || slot >= npcs.length ? null : npcs[slot];
	}

	/** Use the server's sparse slot as the index, even across gaps. */
	public static void forEachNpc(ObjIntConsumer<NPCEntity> visitor) {
		NPCEntity[] npcs = Class93.aClass16_Sub1_Sub5_Sub2Array1;
		for (int slot = 0; slot < npcs.length; slot++) {
			NPCEntity npc = npcs[slot];
			if (npc != null) {
				visitor.accept(npc, slot);
			}
		}
	}
}
