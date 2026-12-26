package com.jagex.game.runetek5.client.scene;

import com.jagex.game.runetek5.GpuFaceNormal;
import com.jagex.game.runetek5.cache.node.PointLight;
import com.jagex.game.runetek5.config.struct.StructTypeList;
import com.jagex.game.runetek5.deob.Class26;
import com.jagex.game.runetek5.deob.Static231;
import com.jagex.game.runetek5.graphics.model.GlModel;
import com.jagex.game.runetek5.scene.ground.Ground;
import com.jagex.game.runetek5.scene.light.Class191;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub6;
import com.jagex.game.runetek5.toolkit.opengl.effect.ReflectingTextureEffect;
import org.openrs2.deob.annotation.OriginalMember;

public final class SceneLighting {
	private SceneLighting() {
	}

	@OriginalMember(owner = "client!gf", name = "k", descriptor = "[Z")
	private static boolean[] aBooleanArray12;

	public static void initialize(boolean enabled) {
		aBooleanArray12 = enabled ? new boolean[65535] : null;
	}

	public static void invalidate(int index) {
		aBooleanArray12[index] = false;
	}

	public static void applyPending() {
		for (int index = 0; index < Ground.anInt7322; index++) {
			if (!aBooleanArray12[index]) {
				Class191 source = StructTypeList.aClass191Array1[index];
				PointLight light = source.aClass4_Sub21_2;
				int level = source.anInt5570;
				int radius = light.method3165() - ReflectingTextureEffect.anInt5747;
				int diameter = (radius * 2 >> Static231.anInt4434) + 1;
				int row = 0;
				int[] mask = new int[diameter * diameter];
				int startX = light.method3160() - radius >> Static231.anInt4434;
				int startZ = light.method3164() - radius >> Static231.anInt4434;
				int endZ = light.method3164() + radius >> Static231.anInt4434;
				if (startZ < 0) {
					row = -startZ;
					startZ = 0;
				}
				if (endZ >= GlModel.anInt3361) {
					endZ = GlModel.anInt3361 - 1;
				}
				for (int z = startZ; z <= endZ; z++) {
					short span = source.aShortArray189[row];
					int skip = span >>> 8;
					int offset = row * diameter + skip;
					int firstX = startX + (span >>> 8);
					int endX = firstX + (span & 0xFF) - 1;
					if (firstX < 0) {
						offset -= firstX;
						firstX = 0;
					}
					if (endX >= GpuFaceNormal.menuOpenWidth) {
						endX = GpuFaceNormal.menuOpenWidth - 1;
					}
					for (int x = firstX; x <= endX; x++) {
						byte tileMask = 1;
						Class16_Sub1 entity = Class26.method648(level, x, z, Class16_Sub1.class);
						if (entity != null && entity.aByte83 != 0) {
							boolean forward = entity.aByte83 == 1;
							int dz = forward ? 1 : -1;
							boolean left = x > firstX || adjacent(source.aShortArray189, row, startX, x, z, dz, startZ, endZ);
							boolean right = x < endX || adjacent(source.aShortArray189, row, startX, x, z, -dz, startZ, endZ);
							tileMask = edgeMask(forward, left, right);
						}
						mask[offset++] = tileMask;
					}
					row++;
				}
				aBooleanArray12[index] = true;
				Class16_Sub1_Sub6.aClass65Array4[level].method4024(light, mask);
			}
		}
	}

	private static boolean adjacent(short[] spans, int row, int startX, int x, int z, int dz, int minZ, int maxZ) {
		if (z + dz < minZ || z + dz > maxZ) {
			return false;
		}
		short span = spans[row + dz];
		int left = startX + (span >>> 8);
		return x > left && x < left + (span & 255);
	}

	static byte edgeMask(boolean forward, boolean left, boolean right) {
		if (left == right) {
			return 1;
		}
		if (forward) {
			return (byte) (left ? 4 : 2);
		}
		return (byte) (left ? 3 : 5);
	}
}
