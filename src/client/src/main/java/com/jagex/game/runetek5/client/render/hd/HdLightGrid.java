package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.scene.CollisionMap;
import java.util.Arrays;

/** Five by five rolling 8-tile zones. Each keeps four independently faded lights. */
final class HdLightGrid {
	static final int SIDE = 5, TILES = SIDE * 8, SIZE = 64;
	// A one-tile apron lets adjacent selections shade the same receiver.
	static final int PITCH = 10, DATA = SIDE * PITCH;
	private final HdLightSelection[] zones = new HdLightSelection[SIDE * SIDE];
	private final int[] keys = new int[zones.length];
	final HdLightSelection fallback = new HdLightSelection();
	final HdLightWalls walls = new HdLightWalls();
	final HdModelLights models = new HdModelLights();
	int blendedModels;
	final float[] pixels = new float[SIZE * SIZE * 4];
	int originX, originZ, populated, blocked, crowded, overlaps;
	boolean dirty;

	HdLightGrid() {
		for (int i = 0; i < zones.length; i++) zones[i] = new HdLightSelection();
		reset();
	}

	void reset() {
		Arrays.fill(keys, Integer.MIN_VALUE);
		for (HdLightSelection zone : zones) zone.reset();
		fallback.reset();
		walls.set(null);
	}

	private HdLightSelection zone(int x, int z) {
		return zones[Math.floorMod(z, SIDE) * SIDE + Math.floorMod(x, SIDE)];
	}

	void begin(int x, int y, int z, CollisionMap map) {
		fallback.begin(x, y, z);
		walls.set(map);
		originX = ((x >> 10) - 2) * 8;
		originZ = ((z >> 10) - 2) * 8;
		for (int j = originZ >> 3; j < (originZ >> 3) + SIDE; j++) {
			for (int i = originX >> 3; i < (originX >> 3) + SIDE; i++) {
				int slot = Math.floorMod(j, SIDE) * SIDE + Math.floorMod(i, SIDE);
				int key = (j << 16) | (i & 65535);
				if (keys[slot] != key) zones[slot].reset();
				keys[slot] = key;
				zones[slot].begin(i * 1024 + 512, y, j * 1024 + 512);
			}
		}
	}

	void offer(Object source, int kind, int x, int y, int z, int rgb, float strength, int radius) {
		offer(source, 0, kind, x, y, z, rgb, strength, radius);
	}

	void offer(Object source, int part, int kind, int x, int y, int z, int rgb, float strength, int radius) {
		fallback.offer(source, part, kind, x, y, z, rgb, strength, radius);
		int left = Math.max(originX >> 3, (x - radius - 128) >> 10);
		int right = Math.min((originX >> 3) + SIDE - 1, (x + radius + 128) >> 10);
		int bottom = Math.max(originZ >> 3, (z - radius - 128) >> 10);
		int top = Math.min((originZ >> 3) + SIDE - 1, (z + radius + 128) >> 10);
		for (int j = bottom; j <= top; j++) {
			for (int i = left; i <= right; i++) {
				// Reject square-corner candidates before they displace visible lights.
				float dx = Math.max(0, Math.abs(x - (i * 1024 + 512)) - 640);
				float dz = Math.max(0, Math.abs(z - (j * 1024 + 512)) - 640);
				if (dx * dx + dz * dz < (float) radius * radius)
					zone(i, j).offer(source, part, kind, x, y, z, rgb, strength, radius);
			}
		}
	}

	HdLightSelection receiver(float x, float z) {
		int tx = (int) x >> 7, tz = (int) z >> 7;
		if (tx < originX || tz < originZ || tx >= originX + TILES || tz >= originZ + TILES) return fallback;
		return zone(tx >> 3, tz >> 3);
	}

	private static float blend(float coordinate, int first) {
		float t = Math.max(0, Math.min(1, (coordinate - (first + 1) * 1024 + 128) / 256F));
		return t * t * (3 - 2 * t);
	}

	HdPointLights model(float[] raw, int count, float x, float y, float z, int radius) {
		models.begin(raw, count, x, y, z, radius, walls);
		int tx = (int) Math.floor(x / 128), tz = (int) Math.floor(z / 128);
		if (tx < originX || tz < originZ || tx >= originX + TILES || tz >= originZ + TILES) {
			models.add(fallback, 1);
		} else {
			int firstX = (tx - 1) >> 3, firstZ = (tz - 1) >> 3;
			float u = blend(x, firstX), v = blend(z, firstZ);
			if (u > 0 || v > 0) blendedModels++;
			for (int j = 0; j <= 1; j++) for (int i = 0; i <= 1; i++) {
				int zx = firstX + i, zz = firstZ + j;
				if (zx < originX >> 3 || zz < originZ >> 3 || zx >= (originX >> 3) + SIDE || zz >= (originZ >> 3) + SIDE) continue;
				models.add(zone(zx, zz), (i == 0 ? 1 - u : u) * (j == 0 ? 1 - v : v));
			}
		}
		return models.finish();
	}

	static int maskOffset(int row, int x, int z) {
		return (((row / SIDE) * PITCH + z + 1) * SIZE + (row % SIDE) * PITCH + x + 1) * 4;
	}

	void finish(int elapsed) {
		Arrays.fill(pixels, 0);
		populated = blocked = crowded = overlaps = 0;
		for (int row = 0; row < zones.length; row++) {
			int left = (row % SIDE) * 8, bottom = (row / SIDE) * 8;
			HdLightSelection selection = zone((originX + left) >> 3, (originZ + bottom) >> 3);
			if (selection.offered - selection.overlaps > HdPointLights.MAX_LIGHTS) crowded++;
			overlaps += selection.overlaps;
			int count = selection.finishRaw(elapsed);
			if (count == 0) continue;
			populated++;
			for (int i = 0; i < count; i++) {
				int off = (row * SIZE + DATA + 2 * i) * 4;
				int src = i * HdPointLights.SCENE_LIGHT_FLOATS;
				float x = pixels[off] = selection.raw[src];
				float y = pixels[off + 1] = selection.raw[src + 1];
				float z = pixels[off + 2] = selection.raw[src + 2];
				float radius = pixels[off + 3] = selection.raw[src + 6];
				System.arraycopy(selection.raw, src + 3, pixels, off + 4, 3);
				for (int tz = bottom - 1; tz <= bottom + 8; tz++) {
					for (int tx = left - 1; tx <= left + 8; tx++) {
						float dx = Math.max(0, Math.abs((originX + tx) * 128 + 64 - x) - 64);
						float dz = Math.max(0, Math.abs((originZ + tz) * 128 + 64 - z) - 64);
						if (dx * dx + dz * dz >= radius * radius) continue;
						if (walls.blocked((int) x >> 7, (int) z >> 7, originX + tx, originZ + tz,
								y, walls.heights.groundY(originX + tx, originZ + tz))) {
							blocked++;
							continue;
						}
						pixels[maskOffset(row, tx - left, tz - bottom) + i] = 1;
					}
				}
			}
		}
		dirty = true;
	}
}
