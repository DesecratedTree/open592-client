package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.scene.SceneAccess;
import com.jagex.game.runetek5.client.scene.SceneEntities;
import com.jagex.game.runetek5.ChatFilter;
import com.jagex.game.runetek5.cache.node.MemoryPool;
import com.jagex.game.runetek5.cache.node.lru.LRUCache;
import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.client.script.ScriptScene;
import com.jagex.game.runetek5.config.mapsprite.MapSpriteType;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub24;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub35;
import com.jagex.game.runetek5.config.particle.ParticleProducerType;
import com.jagex.game.runetek5.deob.Class120;
import com.jagex.game.runetek5.deob.Class4_Sub29;
import com.jagex.game.runetek5.deob.Class50;
import com.jagex.game.runetek5.deob.DequeIterator;
import com.jagex.game.runetek5.deob.FluType;
import com.jagex.game.runetek5.deob.Static17;
import com.jagex.game.runetek5.deob.Static308;
import com.jagex.game.runetek5.deob.Static395;
import com.jagex.game.runetek5.deob.TileMessage;
import com.jagex.game.runetek5.graphics.NativeBillboardFace;
import com.jagex.game.runetek5.graphics.gl.GlCubeTexture;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.graphics.texture.Class27_Sub3;
import com.jagex.game.runetek5.graphics.texture.Class79;
import com.jagex.game.runetek5.scene.Class103;
import com.jagex.game.runetek5.scene.tile.Class16;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatch;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class GameStateOpcodes {
	private GameStateOpcodes() {
	}

	static void execute(int opcode) {
		int local25;
		int local19;
		int local13;
		int local353;
		if (opcode == 3300) {
			intStack[intStackPtr++] = Shadow.anInt5323;
			return;
		}
		if (opcode == 3301) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = Class4_Sub6_Sub24.method3713(false, local19, local13);
			return;
		}
		if (opcode == 3302) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = TileMessage.method5678(local19, local13, false);
			return;
		}
		if (opcode == 3303) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = Class50.method2853(false, local13, local19);
			return;
		}
		if (opcode == 3304) {
			local13 = intStack[--intStackPtr];
			intStack[intStackPtr++] = LRUCache.aClass75_1.method2079(local13).anInt207;
			return;
		}
		if (opcode == 3305) {
			local13 = intStack[--intStackPtr];
			intStack[intStackPtr++] = Static395.anIntArray502[local13];
			return;
		}
		if (opcode == 3306) {
			local13 = intStack[--intStackPtr];
			intStack[intStackPtr++] = ParticleProducerType.anIntArray258[local13];
			return;
		}
		if (opcode == 3307) {
			local13 = intStack[--intStackPtr];
			intStack[intStackPtr++] = Class103.anIntArray207[local13];
			return;
		}
		if (opcode == 3308) {
			byte local4605 = SceneEntities.localPlayer().aByte82;
			local19 = (SceneEntities.localPlayer().anInt6893 >> 7) + SceneAccess.baseX();
			local25 = (SceneEntities.localPlayer().anInt6892 >> 7) + SceneAccess.baseY();
			intStack[intStackPtr++] = (local4605 << 28) + (local19 << 14) + local25;
			return;
		}
		if (opcode == 3309) {
			local13 = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptScene.x(local13);
			return;
		}
		if (opcode == 3310) {
			local13 = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptScene.plane(local13);
			return;
		}
		if (opcode == 3311) {
			local13 = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptScene.y(local13);
			return;
		}
		if (opcode == 3312) {
			intStack[intStackPtr++] = MusicPatch.aBoolean506 ? 1 : 0;
			return;
		}
		if (opcode == 3313) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = Class4_Sub6_Sub24.method3713(true, local19, local13);
			return;
		}
		if (opcode == 3314) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = TileMessage.method5678(local19, local13, true);
			return;
		}
		if (opcode == 3315) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = Class50.method2853(true, local13, local19);
			return;
		}
		if (opcode == 3316) {
			if (GlToolkit.activeChildCount >= 2) {
				intStack[intStackPtr++] = GlToolkit.activeChildCount;
				return;
			}
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 3317) {
			intStack[intStackPtr++] = Class120.anInt5353;
			return;
		}
		if (opcode == 3318) {
			intStack[intStackPtr++] = MapSpriteType.anInt1028;
			return;
		}
		if (opcode == 3321) {
			intStack[intStackPtr++] = DequeIterator.anInt1847;
			return;
		}
		if (opcode == 3322) {
			intStack[intStackPtr++] = Static17.anInt223;
			return;
		}
		if (opcode == 3323) {
			if (Class79.anInt6262 >= 5 && Class79.anInt6262 <= 9) {
				intStack[intStackPtr++] = 1;
				return;
			}
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 3324) {
			if (Class79.anInt6262 >= 5 && Class79.anInt6262 <= 9) {
				intStack[intStackPtr++] = Class79.anInt6262;
				return;
			}
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 3325) {
			intStack[intStackPtr++] = Class4_Sub29.aBoolean423 ? 1 : 0;
			return;
		}
		if (opcode == 3326) {
			intStack[intStackPtr++] = SceneEntities.localPlayer().anInt4345;
			return;
		}
		if (opcode == 3327) {
			intStack[intStackPtr++] = SceneEntities.localPlayer().playerModel.female ? 1 : 0;
			return;
		}
		if (opcode == 3328) {
			intStack[intStackPtr++] = Class16.aBoolean628 && !MemoryPool.aBoolean443 ? 1 : 0;
			return;
		}
		if (opcode == 3329) {
			intStack[intStackPtr++] = Static308.aBoolean486 ? 1 : 0;
			return;
		}
		if (opcode == 3330) {
			local13 = intStack[--intStackPtr];
			intStack[intStackPtr++] = Class4_Sub6_Sub35.method5212(local13);
			return;
		}
		if (opcode == 3331) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = Class27_Sub3.method3185(false, local13, local19);
			return;
		}
		if (opcode == 3332) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = Class27_Sub3.method3185(true, local13, local19);
			return;
		}
		if (opcode == 3333) {
			intStack[intStackPtr++] = ChatFilter.anInt3177;
			return;
		}
		if (opcode == 3335) {
			intStack[intStackPtr++] = NativeBillboardFace.anInt3423;
			return;
		}
		if (opcode == 3336) {
			intStackPtr -= 4;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			local25 = intStack[intStackPtr + 2];
			local353 = intStack[intStackPtr + 3];
			local13 += local19 << 14;
			local13 += local25 << 28;
			local13 += local353;
			intStack[intStackPtr++] = local13;
			return;
		}
		if (opcode == 3337) {
			intStack[intStackPtr++] = GlCubeTexture.anInt3259;
			return;
		}
		if (opcode == 3338) {
			intStack[intStackPtr++] = FluType.method4958();
			return;
		}
		throw new IllegalStateException();
	}
}
