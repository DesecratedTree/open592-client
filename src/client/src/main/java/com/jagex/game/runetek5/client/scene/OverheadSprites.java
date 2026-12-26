package com.jagex.game.runetek5.client.scene;

import com.jagex.game.runetek5.graphics.loginscreen.Class10;
import com.jagex.game.runetek5.deob.Class136;
import com.jagex.game.runetek5.deob.Class180;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub5;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBoxBlur;
import com.jagex.game.runetek5.entity.NPCEntity;
import com.jagex.game.runetek5.entity.PathingEntity;
import com.jagex.game.runetek5.toolkit.opengl.EffectManagerGL;

/** Groups hidden NPC overhead sprites with the visible entity sharing their tile. */
public final class OverheadSprites {

	private OverheadSprites() {
	}

	public static void rebuild() {
		Class180.anInt5369 = 0;
		for (int i = 0; i < Class10.anInt163; i++) {
			NPCEntity npc = SceneEntities.npc(TextureOpBoxBlur.anIntArray412[i]);
			if (!npc.isHidden || npc.getOverheadSprite() == -1) {
				continue;
			}
			int radius = (npc.getSize() - 1) * 64 + 60;
			int x = (npc.anInt6893 - radius) >> 7;
			int z = (npc.anInt6892 - radius) >> 7;
			PathingEntity owner = SceneTileEntities.overheadOwner(x, z, npc.aByte82);
			if (owner == null) {
				continue;
			}
			int ownerId = owner.anInt6037 + (owner instanceof NPCEntity ? 2048 : 0);
			if (owner.overheadStackCount == 0 && owner.getOverheadSprite() != -1) {
				append(owner, ownerId, ownerId);
			}
			append(owner, ownerId, npc.anInt6037 + 2048);
		}
		Class4_Sub6_Sub5.method1387(EffectManagerGL.anIntArray525, 0, Class136.anIntArray290, Class180.anInt5369 - 1);
	}

	private static void append(PathingEntity owner, int ownerId, int spriteSourceId) {
		Class136.anIntArray290[Class180.anInt5369] = ownerId;
		EffectManagerGL.anIntArray525[Class180.anInt5369] = spriteSourceId;
		Class180.anInt5369++;
		owner.overheadStackCount++;
	}
}
