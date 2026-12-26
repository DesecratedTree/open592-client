package com.jagex.game.runetek5.client.scene;

import com.jagex.game.runetek5.deob.Class50_Sub1;
import com.jagex.game.runetek5.entity.grounditem.ObjStackEntity;
import com.jagex.game.runetek5.scene.render.Class70;
import com.jagex.game.runetek5.scene.tile.Class164;
import com.jagex.game.runetek5.toolkit.opengl.OpenGLTextureCache;

/** Live scene origin in world tiles and ground piles in scene tile order. */
public final class SceneAccess {
	private SceneAccess() {
	}

	public static int baseX() {
		return Class50_Sub1.anInt3453;
	}

	public static int baseY() {
		return OpenGLTextureCache.anInt1771;
	}

	@FunctionalInterface
	public interface PileVisitor {
		void accept(ObjStackEntity pile, int sceneX, int sceneY);
	}

	public static void forEachPile(int plane, PileVisitor visitor) {
		Class164[][][] tiles = Class70.aClass164ArrayArrayArray5;
		if (tiles == null || plane < 0 || plane >= tiles.length || tiles[plane] == null) {
			return;
		}
		for (int sceneX = 0; sceneX < tiles[plane].length; sceneX++) {
			Class164[] column = tiles[plane][sceneX];
			if (column == null) {
				continue;
			}
			for (int sceneY = 0; sceneY < column.length; sceneY++) {
				Class164 tile = column[sceneY];
				if (tile != null && tile.aClass16_Sub3_1 instanceof ObjStackEntity) {
					visitor.accept((ObjStackEntity) tile.aClass16_Sub3_1, sceneX, sceneY);
				}
			}
		}
	}
}
