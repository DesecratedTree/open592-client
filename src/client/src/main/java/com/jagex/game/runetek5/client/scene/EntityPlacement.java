package com.jagex.game.runetek5.client.scene;

import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.config.sequence.spot.SpotAnimationType;
import com.jagex.game.runetek5.core.io.BufferedSocket;
import com.jagex.game.runetek5.graphics.loginscreen.Class10;
import com.jagex.game.runetek5.deob.Class183;
import com.jagex.game.runetek5.deob.Class193;
import com.jagex.game.runetek5.deob.Class38;
import com.jagex.game.runetek5.graphics.texture.Class48;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub24;
import com.jagex.game.runetek5.deob.Class4_Sub7;
import com.jagex.game.runetek5.deob.Class4_Sub9;
import com.jagex.game.runetek5.deob.Static283;
import com.jagex.game.runetek5.deob.Static298;
import com.jagex.game.runetek5.deob.Static99;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBoxBlur;
import com.jagex.game.runetek5.entity.NPCEntity;
import com.jagex.game.runetek5.entity.PathingEntity;
import com.jagex.game.runetek5.entity.PlayerEntity;
import com.jagex.game.runetek5.entity.pathingentity.EasedAngle;
import com.jagex.game.runetek5.graphics.texture.water.GLBillowTextureData;
import org.openrs2.deob.annotation.Pc;

/** Resolves overlapping players and NPCs using the client's per-tile priority grids. */
public final class EntityPlacement {

	private EntityPlacement() {
	}

	static boolean aligned(int x, int z, int size) {
		int offset = (size & 1) * 64;
		return (x & 127) == offset && (z & 127) == offset;
	}

	static int footprintRadius(int size) {
		return size == 1 ? 0 : (size - 1) * 64 + 60;
	}

	static boolean suppressAnimations(int setting, int players) {
		return setting == 1 && players > 200 || setting == 0 && players > 50;
	}

	private static PathingEntity entityAt(int index, int playerCount, int[] playerIds) {
		if (index < playerCount) {
			return SceneEntities.player(playerIds[index]);
		}
		return SceneEntities.npc(TextureOpBoxBlur.anIntArray412[index - playerCount]);
	}

	public static void resetDrawPriorities() {
		for (@Pc(1) int x = 0; x < GLBillowTextureData.anInt5666; x++) {
			@Pc(6) int[] row = EasedAngle.anIntArrayArray8[x];
			for (@Pc(8) int z = 0; z < Static283.anInt5187; z++) {
				row[z] = 0;
			}
		}
	}

	static void record(int[] priorities, int[] counts, int z, int priority) {
		if (priority > priorities[z]) {
			priorities[z] = priority;
			counts[z] = 1;
		} else if (priority == priorities[z]) {
			counts[z]++;
		}
	}

	public static void updateDrawPriority(int level) {
		int playerCount = Class4_Sub7.anInt606;
		int[] playerIds = Static99.anIntArray157;
		for (int i = 0; i < playerCount + Class10.anInt163; i++) {
			PathingEntity entity = entityAt(i, playerCount, playerIds);
			if (entity.aByte82 != level || entity.worldPriority < 0) {
				continue;
			}
			int size = entity.getSize();
			if (!aligned(entity.anInt6893, entity.anInt6892, size)) {
				continue;
			}
			int radius = footprintRadius(size);
			int minX = (entity.anInt6893 - radius) >> 7;
			int minZ = (entity.anInt6892 - radius) >> 7;
			int maxX = (entity.anInt6893 + radius) >> 7;
			int maxZ = (entity.anInt6892 + radius) >> 7;
			for (int x = minX; x <= maxX; x++) {
				for (int z = minZ; z <= maxZ; z++) {
					record(EasedAngle.anIntArrayArray8[x], Class4_Sub9.anIntArrayArray7[x], z, entity.worldPriority);
				}
			}
		}
	}

	public static void positionEntitiesOnPlane(int level) {
		int playerCount = Class4_Sub7.anInt606;
		int[] playerIds = Static99.anIntArray157;
		int count = Class48.aBoolean508 ? playerCount : playerCount + Class10.anInt163;
		for (int i = 0; i < count; i++) {
			PathingEntity entity = entityAt(i, playerCount, playerIds);
			if (entity.aByte82 != level) {
				continue;
			}
			entity.overheadStackCount = 0;
			if (entity.worldPriority < 0) {
				entity.isHidden = false;
				continue;
			}
			int size = entity.getSize();
			if (!aligned(entity.anInt6893, entity.anInt6892, size)) {
				entity.isHidden = false;
				continue;
			}
			if (!claimTiles(entity, size)) {
				entity.isHidden = true;
				continue;
			}
			entity.isHidden = false;
			place(entity);
		}
	}

	public static void positionUnaligned() {
		int players = Class4_Sub7.anInt606;
		int[] ids = Static99.anIntArray157;
		int count = Class48.aBoolean508 ? players : players + Class10.anInt163;
		for (int i = 0; i < count; i++) {
			PathingEntity entity = entityAt(i, players, ids);
			if (entity.worldPriority >= 0 && !aligned(entity.anInt6893, entity.anInt6892, entity.getSize())) {
				place(entity);
			}
		}
	}

	private static void place(PathingEntity entity) {
		if (entity instanceof PlayerEntity && entity.aClass4_Sub23_3 != null
				&& Shadow.anInt5323 >= entity.aClass4_Sub23_3.anInt3191
				&& Shadow.anInt5323 < entity.aClass4_Sub23_3.anInt3202) {
			((PlayerEntity) entity).shouldSuppressMovingAnimation = false;
		}
		entity.anInt6889 = BufferedSocket.method135(entity.anInt6893, entity.aByte82, entity.anInt6892);
		Class193.method4385(entity, true);
	}

	private static boolean claimTiles(PathingEntity entity, int size) {
		if (size == 1) {
			int x = entity.anInt6893 >> 7;
			int z = entity.anInt6892 >> 7;
			if (entity.worldPriority != EasedAngle.anIntArrayArray8[x][z]) {
				return false;
			}
			if (Class4_Sub9.anIntArrayArray7[x][z] > 1) {
				Class4_Sub9.anIntArrayArray7[x][z]--;
				return false;
			}
			return true;
		}
		int radius = footprintRadius(size);
		int minX = (entity.anInt6893 - radius) >> 7;
		int minZ = (entity.anInt6892 - radius) >> 7;
		int maxX = (entity.anInt6893 + radius) >> 7;
		int maxZ = (entity.anInt6892 + radius) >> 7;
		if (Static298.method4083(maxZ, minZ, maxX, entity.worldPriority, minX)) {
			return true;
		}
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				if (entity.worldPriority == EasedAngle.anIntArrayArray8[x][z]) {
					Class4_Sub9.anIntArrayArray7[x][z]--;
				}
			}
		}
		return false;
	}

	public static void calculateEntityPriorities() {
		scorePlayers();
		scoreNpcs();
		boostTargets();
	}

	private static boolean inBounds(PathingEntity entity) {
		return entity.aShort94 >= 0 && entity.aShort96 >= 0
				&& entity.aShort97 < GLBillowTextureData.anInt5666 && entity.aShort95 < Static283.anInt5187;
	}

	private static int baseScore(PathingEntity entity) {
		int score = entity.isHidden ? 0 : 1;
		if (entity.anInt6072 > Shadow.anInt5323) {
			score += 2;
		}
		return score + ((5 - entity.getSize()) << 2);
	}

	private static void scorePlayers() {
		int count = Class4_Sub7.anInt606;
		int[] ids = Static99.anIntArray157;
		boolean suppress = suppressAnimations(TextureOpBrightness.aClass50_Sub1_1.anInt3433, count);
		for (int i = 0; i < count; i++) {
			PlayerEntity player = SceneEntities.player(ids[i]);
			if (!player.hasAppearance()) {
				player.worldPriority = -1;
				continue;
			}
			player.method5346();
			if (!inBounds(player)) {
				player.worldPriority = -1;
				continue;
			}
			player.shouldSuppressMovingAnimation = player.aBoolean562 && suppress;
			if (player == SceneEntities.localPlayer()) {
				player.worldPriority = Integer.MAX_VALUE;
				continue;
			}
			int score = baseScore(player);
			if (player.pMapdot) {
				score += 512;
			} else {
				score += SpotAnimationType.anInt4991 == 0 ? 32 : 128;
				score += 256;
			}
			player.worldPriority = score + 1;
		}
	}

	private static void scoreNpcs() {
		for (int i = 0; i < Class10.anInt163; i++) {
			NPCEntity npc = SceneEntities.npc(TextureOpBoxBlur.anIntArray412[i]);
			if (!npc.hasType() || !npc.npcType.resolvesToNpc(Class4_Sub6_Sub24.aClass114_1)) {
				npc.worldPriority = -1;
				continue;
			}
			npc.method5346();
			if (!inBounds(npc)) {
				npc.worldPriority = -1;
				continue;
			}
			int score = baseScore(npc);
			if (SpotAnimationType.anInt4991 == 0) {
				score += npc.npcType.aBoolean685 ? 64 : 128;
			} else if (SpotAnimationType.anInt4991 == 1) {
				score += npc.npcType.aBoolean685 ? 32 : 64;
			}
			if (npc.npcType.highPriority) {
				score += 1024;
			} else if (!npc.npcType.aBoolean680) {
				score += 256;
			}
			npc.worldPriority = score + 1;
		}
	}

	private static void boostTargets() {
		for (int i = 0; i < Class183.aClass38Array1.length; i++) {
			@Pc(226) Class38 target = Class183.aClass38Array1[i];
			if (target != null) {
				if (target.anInt891 == 1) {
					@Pc(237) NPCEntity npc = SceneEntities.npc(target.anInt885);
					if (npc != null && npc.worldPriority >= 0) {
						npc.worldPriority += 2048;
					}
				} else if (target.anInt891 == 10) {
					@Pc(258) PlayerEntity player = SceneEntities.player(target.anInt885);
					if (player != null && player != SceneEntities.localPlayer() && player.worldPriority >= 0) {
						player.worldPriority += 2048;
					}
				}
			}
		}
	}
}
