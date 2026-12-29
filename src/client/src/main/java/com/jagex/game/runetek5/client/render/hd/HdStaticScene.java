package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.buffer.ArrayBufferGL;
import com.jagex.game.runetek5.deob.Class177;
import com.jagex.game.runetek5.graphics.model.GlModel;
import com.jagex.game.runetek5.graphics.model.Model;
import com.jagex.game.runetek5.scene.tile.*;
import java.util.ArrayList;
import java.util.List;

/** Frame-local static objects, selected independently of the camera frustum. */
public final class HdStaticScene {
	static final int RADIUS = 20;
	final List<HdShadowCaster> objects = new ArrayList<>();
	private int uploads;
	int links;

	void clear() {
		objects.clear();
		uploads = links = 0;
	}

	public boolean reserveUpload() {
		if (uploads >= 4) return false;
		uploads++;
		return true;
	}

	void collect(Class164[][][] planes, int x, int z, byte[][][] masks, int roofPlane, byte hidden,
			int first, int limit, int minX, int maxX, int minZ, int maxZ) {
		int left = Math.max(minX, x - RADIUS), bottom = Math.max(minZ, z - RADIUS);
		int right = Math.min(maxX, x + RADIUS + 1), top = Math.min(maxZ, z + RADIUS + 1);
		for (int p = first; p < limit; p++) {
			Class164[][] tiles = planes[p];
			for (int i = left; i < right; i++) {
				for (int j = bottom; j < top; j++) {
					Class164 tile = tiles[i][j];
					if (tile == null || masks != null && p >= roofPlane && masks[p][i][j] == hidden) continue;
					for (Class164 t = tile; t != null; t = t.aClass164_1) {
						if (t != tile) links++;
						wall(t.aClass16_Sub5_2, tile.aBoolean464);
						wall(t.aClass16_Sub5_3, tile.aBoolean464);
						for (Class7 node = t.aClass7_3; node != null; node = node.aClass7_1) {
							if (!(node.aClass16_Sub1_1 instanceof Class16_Sub1_Sub6)) continue;
							Class16_Sub1_Sub6 loc = (Class16_Sub1_Sub6) node.aClass16_Sub1_1;
							if (i != Math.max(left, loc.aShort94) || j != Math.max(bottom, loc.aShort96)) continue;
							boolean visible = visible(tiles, loc.aShort94, loc.aShort97, loc.aShort96, loc.aShort95);
							add(loc.aClass110_7, loc.anInt6893, loc.anInt6889, loc.anInt6892, visible);
						}
					}
				}
			}
		}
	}

	// One visible tile means the normal model path already owns the shadow.
	static boolean visible(Class164[][] tiles, int x0, int x1, int z0, int z1) {
		for (int x = Math.max(0, x0); x <= x1 && x < tiles.length; x++) {
			for (int z = Math.max(0, z0); z <= z1 && z < tiles[x].length; z++) {
				if (tiles[x][z] != null && tiles[x][z].aBoolean464) return true;
			}
		}
		return false;
	}

	private void wall(Class16_Sub5 wall, boolean visible) {
		if (wall instanceof Class16_Sub5_Sub2) ((Class16_Sub5_Sub2) wall).collectHd(this, visible);
	}

	public void add(Model model, int x, int y, int z, boolean visible) {
		if (model instanceof GlModel) ((GlModel) model).collectHd(this, x, y, z, visible);
	}

	public void batch(Class177 vertices, Class177 colours, ArrayBufferGL indices, int[] ranges, short[] materials,
			int x, int y, int z, int radius, int minY, int maxY, boolean visible) {
		float[] transform = null;
		HdShadowCaster last = null;
		for (int i = 1; i < ranges.length; i++) {
			int start = ranges[i - 1], end = ranges[i];
			if (start < 0 || end <= start || end > materials.length) continue;
			int material = materials[start] & 65535;
			if (material != 65535 && !HdMaterialMap.isShadeableModel(material, true, false)) continue;
			if (transform == null) {
				transform = HdShadowMap.identity();
				transform[12] = x;
				transform[13] = y;
				transform[14] = z;
			}
			if (last != null && last.append(vertices, indices, start * 3, (end - start) * 3, transform)) continue;
			last = new HdShadowCaster(vertices, indices, start * 3, (end - start) * 3, transform, radius, minY, maxY);
			last.tileCulled = !visible;
			last.colours = colours;
			objects.add(last);
		}
	}
}
