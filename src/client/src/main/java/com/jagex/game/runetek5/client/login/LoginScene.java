package com.jagex.game.runetek5.client.login;

import com.jagex.game.runetek5.client.scene.SceneEntities;
import com.jagex.game.runetek5.cache.node.GpuPointLight;
import com.jagex.game.runetek5.cache.node.lru.ClientScript;
import com.jagex.game.runetek5.config.item.ItemType;
import com.jagex.game.runetek5.deob.CacheableNodeByteArray;
import com.jagex.game.runetek5.deob.Class145_Sub2;
import com.jagex.game.runetek5.scene.tile.Class16_Sub2;
import com.jagex.game.runetek5.deob.Class196;
import com.jagex.game.runetek5.scene.Class3_Sub3;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub23;
import com.jagex.game.runetek5.deob.Class4_Sub5;
import com.jagex.game.runetek5.deob.Class4_Sub7;
import com.jagex.game.runetek5.deob.Class56;
import com.jagex.game.runetek5.graphics.texture.Class79_Sub1;
import com.jagex.game.runetek5.deob.FluType;
import com.jagex.game.runetek5.deob.RuntimeException_Sub1;
import com.jagex.game.runetek5.deob.Static145;
import com.jagex.game.runetek5.deob.Static283;
import com.jagex.game.runetek5.deob.Static395;
import com.jagex.game.runetek5.entity.NPCEntity;
import com.jagex.game.runetek5.graphics.light.LightGL;
import com.jagex.game.runetek5.graphics.model.particle.EmissiveTriangle;
import com.jagex.game.runetek5.graphics.model.particle.ParticleBinaryTree;
import com.jagex.game.runetek5.graphics.texture.water.GLBillowTextureData;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatch;
import com.jagex.game.runetek5.vardomain.PlayerVarDomain;
import org.openrs2.deob.annotation.Pc;

/** Ambient NPC and camera updates on the login screen. */
final class LoginScene {

	private LoginScene() {
	}

	static void tick() {
		LightGL.npcCount++;
		Class79_Sub1.method4870(-1, null, -1);
		EmissiveTriangle.method697(null, -1, -1);
		Class16_Sub2.method3582();
		MusicPatch.anInt5640++;
		for (int i = 0; i < 32768; i++) {
			NPCEntity npc = SceneEntities.npc(i);
			if (npc == null || (npc.npcType.aByte99 & 1) == 0) {
				continue;
			}
			int size = npc.getSize();
			if ((npc.npcType.aByte99 & 2) != 0 && npc.pathPointer == 0 && Math.random() * 1000.0D < 10.0D) {
				wander(npc, size);
			}
			Static395.method5163(true, npc);
			int angle = GpuPointLight.method2424(npc);
			Class145_Sub2.method5628(npc, RuntimeException_Sub1.anInt4620, Class56.anInt1655, angle);
			FluType.method4959(npc);
		}
		if (CacheableNodeByteArray.anInt4506 == 0 && ItemType.anInt6183 == 0) {
			if (Class3_Sub3.anInt2386 == 2) {
				Class196.method4430();
			} else {
				Class4_Sub5.method514();
			}
			if (Class4_Sub23.anInt3197 >> 7 < 14 || GLBillowTextureData.anInt5666 - 14 <= Class4_Sub23.anInt3197 >> 7 || Static145.anInt2906 >> 7 < 14 || Static145.anInt2906 >> 7 >= Static283.anInt5187 - 14) {
				Class4_Sub12_Sub1.method1134();
			}
		}
	}

	static int clampTile(int tile, int extent, int size) {
		return tile < 0 ? 0 : Math.min(tile, extent - size - 1);
	}

	private static void wander(NPCEntity npc, int size) {
		int dx = (int) Math.round(Math.random() * 10.0D - 5.0D);
		int dy = (int) Math.round(Math.random() * 10.0D - 5.0D);
		if (dx == 0 && dy == 0) {
			return;
		}
		int x = clampTile(npc.movementBaseX[0] + dx, GLBillowTextureData.anInt5666, size);
		int y = clampTile(npc.movementBaseY[0] + dy, Static283.anInt5187, size);
		@Pc(183) int steps = ClientScript.method49(PlayerVarDomain.aClass213Array1[npc.aByte82], npc.movementBaseX[0], x, size, y, size, 0, Class4_Sub7.anIntArray36, 0, true, ParticleBinaryTree.anIntArray498, npc.movementBaseY[0], size, -1);
		if (steps > 0) {
			if (steps > 9) {
				steps = 9;
			}
			for (@Pc(195) int i = 0; i < steps; i++) {
				npc.movementBaseX[i] = ParticleBinaryTree.anIntArray498[steps - i - 1];
				npc.movementBaseY[i] = Class4_Sub7.anIntArray36[steps - i - 1];
				npc.movementQueueSpeed[i] = 1;
			}
			npc.pathPointer = steps;
		}
	}
}
