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
	static final int RADIUS = 32;
	final HdMirrorGround[] ground = {new HdMirrorGround(), new HdMirrorGround(), new HdMirrorGround(), new HdMirrorGround()};
	boolean reflectScene;
	private Runnable deferredMirror;
	List<HdShadowCaster> objects = new ArrayList<>();
	private List<HdShadowCaster> previous = new ArrayList<>();
	private int uploads, scenePlane;
	int links;

	/** Avoid scanning the full draw area in dry scenes. A newly visible pool still gets this frame's scene. */
	void select(boolean shadows, boolean water, boolean wasReflecting, Runnable collectTiles) {
		reflectScene = water && wasReflecting;
		if (shadows || reflectScene) collectTiles.run();
		else previous.clear();
		deferredMirror = water && !reflectScene ? collectTiles : null;
	}

	void prepareMirror() {
		if (deferredMirror == null) return;
		Runnable collectTiles = deferredMirror;
		deferredMirror = null;
		// The shadow queue already owns its casters. Preserve the frame's remaining upload allowance.
		restartObjects();
		links = 0;
		reflectScene = true;
		collectTiles.run();
	}

	// Keep just the previous traversal. Repeated clears before the next
	// above-water traversal must not discard the reusable snapshots.
	private void restartObjects() {
		if (objects.isEmpty()) return;
		List<HdShadowCaster> scratch = previous;
		previous = objects;
		objects = scratch;
		objects.clear();
	}

	void release() {
		clear();
		previous.clear();
		for (int p = 0; p < ground.length; p++) ground[p] = new HdMirrorGround();
	}

	void clear() {
		deferredMirror = null;
		restartObjects();
		for (HdMirrorGround plane : ground) plane.begin();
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
		if (reflectScene) {
			left = minX;
			right = maxX;
			bottom = minZ;
			top = maxZ;
		}
		for (int p = first; p < limit; p++) {
			scenePlane = p;
			Class164[][] tiles = planes[p];
			for (int i = left; i < right; i++) {
				for (int j = bottom; j < top; j++) {
					Class164 tile = tiles[i][j];
					if (tile == null || masks != null && p >= roofPlane && masks[p][i][j] == hidden) continue;
					for (Class164 t = tile; t != null; t = t.aClass164_1) {
						if (t != tile) links++;
						// Bridges shift scene slots down while retaining their original ground plane.
						int plane = t.aByte53 & 255;
						if (reflectScene && plane < ground.length) ground[plane].add(i, j);
						decoration(t.aClass16_Sub2_2, tile.aBoolean464);
						decoration(t.aClass16_Sub2_3, tile.aBoolean464);
						if (t.aClass16_Sub4_2 instanceof Class16_Sub4_Sub3)
							((Class16_Sub4_Sub3) t.aClass16_Sub4_2).collectHd(this, tile.aBoolean464);
						wall(t.aClass16_Sub5_2, tile.aBoolean464);
						wall(t.aClass16_Sub5_3, tile.aBoolean464);
						for (Class7 node = t.aClass7_3; node != null; node = node.aClass7_1) {
							if (!(node.aClass16_Sub1_1 instanceof Class16_Sub1_Sub6)) continue;
							Class16_Sub1_Sub6 loc = (Class16_Sub1_Sub6) node.aClass16_Sub1_1;
							if (i != Math.max(left, loc.aShort94) || j != Math.max(bottom, loc.aShort96)) continue;
							boolean visible = visible(tiles, loc.aShort94, loc.aShort97, loc.aShort96, loc.aShort95);
							int firstBatch = objects.size();
							add(loc.aClass110_7, loc.anInt6893, loc.anInt6889, loc.anInt6892, visible);
							for (int k = firstBatch; k < objects.size(); k++) objects.get(k).snowReceiver = true;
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

	private void decoration(Class16_Sub2 decoration, boolean visible) {
		if (decoration instanceof Class16_Sub2_Sub1) ((Class16_Sub2_Sub1) decoration).collectHd(this, visible);
	}

	private void wall(Class16_Sub5 wall, boolean visible) {
		if (wall instanceof Class16_Sub5_Sub2) ((Class16_Sub5_Sub2) wall).collectHd(this, visible);
	}

	public void add(Model model, int x, int y, int z, boolean visible) {
		if (model instanceof GlModel) ((GlModel) model).collectHd(this, x, y, z, visible);
	}

	public void batch(Class177 vertices, Class177 colours, Class177 uv, boolean opaqueNormals,
			ArrayBufferGL indices, int[] ranges, short[] materials,
			int x, int y, int z, int radius, int minY, int maxY, boolean visible) {
		float[] transform = null;

		for (int i = 1; i < ranges.length; i++) {
			int start = ranges[i - 1], end = ranges[i];
			if (start < 0 || end <= start || end > materials.length) continue;
			// Merge adjacent runs before matching so cached casters remain immutable.
			while (i + 1 < ranges.length && end < materials.length && materials[end] == materials[start]
					&& ranges[i + 1] > end && ranges[i + 1] <= materials.length) end = ranges[++i];
			int material = materials[start] & 65535;
			if (material == 65535) material = -1;
			int slot = objects.size();
			HdShadowCaster cached = slot < previous.size() ? previous.get(slot) : null;
			boolean nativeOnly = !opaqueNormals || material >= 0 && !HdMaterialMap.isShadeableModel(material, true);
			if (cached != null && cached.indices == indices && cached.index == start * 3
					&& cached.count == (end - start) * 3 && cached.material == material
					&& cached.plane == scenePlane && cached.tileCulled != visible && cached.nativeOnly == nativeOnly
					&& cached.radius == radius && cached.minY == minY && cached.maxY == maxY
					&& cached.worldMatrix[12] == x && cached.worldMatrix[13] == y && cached.worldMatrix[14] == z
					&& cached.matchesSurface(vertices, colours, uv)) {
				cached.snowReceiver = false;
				objects.add(cached);
				continue;
			}
			if (transform == null) {
				transform = HdShadowMap.identity();
				transform[12] = x;
				transform[13] = y;
				transform[14] = z;
			}
			HdShadowCaster last = new HdShadowCaster(vertices, indices, start * 3, (end - start) * 3, transform, radius, minY, maxY);
			last.plane = scenePlane;
			last.tileCulled = !visible;
			last.nativeOnly = nativeOnly;
			last.surface(colours, uv, material);
			objects.add(last);
		}
	}
}
