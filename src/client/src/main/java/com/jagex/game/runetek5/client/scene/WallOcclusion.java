package com.jagex.game.runetek5.client.scene;

import com.jagex.game.runetek5.cache.node.lru.CacheableNode;
import com.jagex.game.runetek5.deob.Class177;
import com.jagex.game.runetek5.deob.Class4_Sub18;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub11;
import com.jagex.game.runetek5.deob.Static209;
import com.jagex.game.runetek5.deob.Static231;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub6;
import com.jagex.game.runetek5.toolkit.opengl.effect.ReflectingTextureEffect;

public final class WallOcclusion {
	private WallOcclusion() {
	}

	public static boolean isOccluded(int level, int x, int z, int orientation) {
		if (!Class4_Sub18.method2030(level, x, z)) {
			return false;
		}
		int worldX = x << Static231.anInt4434;
		int worldZ = z << Static231.anInt4434;
		int base = Class16_Sub1_Sub6.aClass65Array4[level].l(x, z) - 1;
		int middle = base - (0x78 << Static231.anInt4434 - 7);
		int top = base - (0xE6 << Static231.anInt4434 - 7);
		int centre = base - (0xEE << Static231.anInt4434 - 7);
		if (orientation == 1) {
			if (worldX > Class4_Sub1_Sub11.anInt3073) {
				if (!Class177.method4088(worldX, base, worldZ)) {
					return false;
				}
				if (!Class177.method4088(worldX, base, worldZ + ReflectingTextureEffect.anInt5747)) {
					return false;
				}
				if (!Class177.method4088(worldX, base, worldZ + CacheableNode.anInt5935)) {
					return false;
				}
			}
			if (level > 0) {
				if (!Class177.method4088(worldX, middle, worldZ)) {
					return false;
				}
				if (!Class177.method4088(worldX, middle, worldZ + ReflectingTextureEffect.anInt5747)) {
					return false;
				}
				if (!Class177.method4088(worldX, middle, worldZ + CacheableNode.anInt5935)) {
					return false;
				}
			}
			if (!Class177.method4088(worldX, top, worldZ)) {
				return false;
			} else if (Class177.method4088(worldX, top, worldZ + ReflectingTextureEffect.anInt5747)) {
				return Class177.method4088(worldX, top, worldZ + CacheableNode.anInt5935);
			} else {
				return false;
			}
		} else if (orientation == 2) {
			if (worldZ < Static209.anInt3921) {
				if (!Class177.method4088(worldX, base, worldZ + CacheableNode.anInt5935)) {
					return false;
				}
				if (!Class177.method4088(worldX + ReflectingTextureEffect.anInt5747, base, worldZ + CacheableNode.anInt5935)) {
					return false;
				}
				if (!Class177.method4088(worldX + CacheableNode.anInt5935, base, worldZ + CacheableNode.anInt5935)) {
					return false;
				}
			}
			if (level > 0) {
				if (!Class177.method4088(worldX, middle, worldZ + CacheableNode.anInt5935)) {
					return false;
				}
				if (!Class177.method4088(worldX + ReflectingTextureEffect.anInt5747, middle, worldZ + CacheableNode.anInt5935)) {
					return false;
				}
				if (!Class177.method4088(worldX + CacheableNode.anInt5935, middle, worldZ + CacheableNode.anInt5935)) {
					return false;
				}
			}
			if (!Class177.method4088(worldX, top, worldZ + CacheableNode.anInt5935)) {
				return false;
			} else if (Class177.method4088(worldX + ReflectingTextureEffect.anInt5747, top, worldZ + CacheableNode.anInt5935)) {
				return Class177.method4088(worldX + CacheableNode.anInt5935, top, worldZ + CacheableNode.anInt5935);
			} else {
				return false;
			}
		} else if (orientation == 4) {
			if (worldX < Class4_Sub1_Sub11.anInt3073) {
				if (!Class177.method4088(worldX + CacheableNode.anInt5935, base, worldZ)) {
					return false;
				}
				if (!Class177.method4088(worldX + CacheableNode.anInt5935, base, worldZ + ReflectingTextureEffect.anInt5747)) {
					return false;
				}
				if (!Class177.method4088(worldX + CacheableNode.anInt5935, base, worldZ + CacheableNode.anInt5935)) {
					return false;
				}
			}
			if (level > 0) {
				if (!Class177.method4088(worldX + CacheableNode.anInt5935, middle, worldZ)) {
					return false;
				}
				if (!Class177.method4088(worldX + CacheableNode.anInt5935, middle, worldZ + ReflectingTextureEffect.anInt5747)) {
					return false;
				}
				if (!Class177.method4088(worldX + CacheableNode.anInt5935, middle, worldZ + CacheableNode.anInt5935)) {
					return false;
				}
			}
			if (!Class177.method4088(worldX + CacheableNode.anInt5935, top, worldZ)) {
				return false;
			} else if (Class177.method4088(worldX + CacheableNode.anInt5935, top, worldZ + ReflectingTextureEffect.anInt5747)) {
				return Class177.method4088(worldX + CacheableNode.anInt5935, top, worldZ + CacheableNode.anInt5935);
			} else {
				return false;
			}
		} else if (orientation == 8) {
			if (worldZ > Static209.anInt3921) {
				if (!Class177.method4088(worldX, base, worldZ)) {
					return false;
				}
				if (!Class177.method4088(worldX + ReflectingTextureEffect.anInt5747, base, worldZ)) {
					return false;
				}
				if (!Class177.method4088(worldX + CacheableNode.anInt5935, base, worldZ)) {
					return false;
				}
			}
			if (level > 0) {
				if (!Class177.method4088(worldX, middle, worldZ)) {
					return false;
				}
				if (!Class177.method4088(worldX + ReflectingTextureEffect.anInt5747, middle, worldZ)) {
					return false;
				}
				if (!Class177.method4088(worldX + CacheableNode.anInt5935, middle, worldZ)) {
					return false;
				}
			}
			if (!Class177.method4088(worldX, top, worldZ)) {
				return false;
			} else if (Class177.method4088(worldX + ReflectingTextureEffect.anInt5747, top, worldZ)) {
				return Class177.method4088(worldX + CacheableNode.anInt5935, top, worldZ);
			} else {
				return false;
			}
		} else if (!Class177.method4088(worldX + ReflectingTextureEffect.anInt5747, centre, worldZ + ReflectingTextureEffect.anInt5747)) {
			return false;
		} else if (orientation == 16) {
			return Class177.method4088(worldX, top, worldZ + CacheableNode.anInt5935);
		} else if (orientation == 32) {
			return Class177.method4088(worldX + CacheableNode.anInt5935, top, worldZ + CacheableNode.anInt5935);
		} else if (orientation == 64) {
			return Class177.method4088(worldX + CacheableNode.anInt5935, top, worldZ);
		} else if (orientation == 128) {
			return Class177.method4088(worldX, top, worldZ);
		} else {
			return true;
		}
	}
}
