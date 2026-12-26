package com.jagex.game.runetek5.client.scene;

import com.jagex.game.runetek5.entity.PathingEntity;
import com.jagex.game.runetek5.scene.render.Class70;
import com.jagex.game.runetek5.scene.tile.Class164;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1;
import com.jagex.game.runetek5.scene.tile.Class7;

public final class SceneTileEntities {
	private SceneTileEntities() {
	}

	public static void remove(Class16_Sub1 entity) {
		Class164[][] plane = Class70.aClass164ArrayArrayArray5[entity.aByte82];
		for (int x = entity.aShort94; x <= entity.aShort97; x++) {
			for (int z = entity.aShort96; z <= entity.aShort95; z++) {
				Class164 tile = plane[x][z];
				if (tile != null) {
					unlink(tile, entity);
				}
			}
		}
	}

	static void unlink(Class164 tile, Class16_Sub1 entity) {
		Class7 previous = null;
		for (Class7 link = tile.aClass7_3; link != null; link = link.aClass7_1) {
			if (link.aClass16_Sub1_1 == entity) {
				if (previous == null) {
					tile.aClass7_3 = link.aClass7_1;
				} else {
					previous.aClass7_1 = link.aClass7_1;
				}
				link.method85();
				break;
			}
			previous = link;
		}
		tile.aByte50 = 0;
		for (Class7 link = tile.aClass7_3; link != null; link = link.aClass7_1) {
			tile.aByte50 |= link.anInt118;
		}
	}

	public static PathingEntity overheadOwner(int x, int z, int level) {
		return overheadOwner(Class70.aClass164ArrayArrayArray5[level][x][z], x, z);
	}

	// Rank by the area remaining from this tile to the far corner. First wins ties.
	static PathingEntity overheadOwner(Class164 tile, int x, int z) {
		if (tile == null) {
			return null;
		}
		PathingEntity owner = null;
		int bestArea = -1;
		for (Class7 link = tile.aClass7_3; link != null; link = link.aClass7_1) {
			if (!(link.aClass16_Sub1_1 instanceof PathingEntity)) {
				continue;
			}
			PathingEntity candidate = (PathingEntity) link.aClass16_Sub1_1;
			int radius = (candidate.getSize() - 1) * 64 + 60;
			int minX = (candidate.anInt6893 - radius) >> 7;
			int minZ = (candidate.anInt6892 - radius) >> 7;
			int maxX = (candidate.anInt6893 + radius) >> 7;
			int maxZ = (candidate.anInt6892 + radius) >> 7;
			if (x >= minX && x <= maxX && z >= minZ && z <= maxZ) {
				int area = (maxX + 1 - x) * (maxZ + 1 - z);
				if (area > bestArea) {
					owner = candidate;
					bestArea = area;
				}
			}
		}
		return owner;
	}
}
