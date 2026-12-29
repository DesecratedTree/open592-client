package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.deob.Class65;
import com.jagex.game.runetek5.scene.tile.Class16_Sub5;
import com.jagex.game.runetek5.scene.tile.Class16_Sub5_Sub2;
import java.util.Arrays;

/** Cardinal edge heights in the same local coordinates as the light grid. Negative Y is up. */
final class HdWallHeights {
	private static final int SIDE = 51;
	private final int[] tops = new int[SIDE * SIDE * 2];
	private int left, bottom;
	private Class65 ground;
	int measured, cleared;

	void begin(int x, int z, Class65 ground) {
		left = x - 25;
		bottom = z - 25;
		this.ground = ground;
		measured = cleared = 0;
		Arrays.fill(tops, Integer.MAX_VALUE);
	}

	float groundY(int x, int z) {
		if (ground == null || x < 0 || z < 0 || x >= ground.anInt5262 || z >= ground.anInt5258)
			return Float.NaN;
		return ground.a(x * 128 + 64, z * 128 + 64);
	}

	void collect(int x, int z, Class16_Sub5 wall) {
		if (!(wall instanceof Class16_Sub5_Sub2)) return;
		Class16_Sub5_Sub2 fixed = (Class16_Sub5_Sub2) wall;
		if (fixed.aClass110_6 == null) return;
		int min = fixed.aClass110_6.setOffsets();
		if (min >= fixed.aClass110_6.WA()) return;
		record(x, z, wall.anInt6551, fixed.hdBaseHeight() + min);
	}

	private int index(int x, int z, boolean horizontal) {
		x -= left;
		z -= bottom;
		return x < 0 || z < 0 || x >= SIDE || z >= SIDE ? -1 : (z * SIDE + x) * 2 + (horizontal ? 1 : 0);
	}

	void record(int x, int z, int direction, int top) {
		// The scene uses west, north, east and south masks 1, 2, 4 and 8.
		if (direction != 1 && direction != 2 && direction != 4 && direction != 8) return;
		int key = index(direction == 4 ? x + 1 : x, direction == 2 ? z + 1 : z, (direction & 10) != 0);
		if (key < 0) return;
		tops[key] = Math.min(tops[key], top);
		measured++;
	}

	boolean clears(int x, int z, int dx, int dz, float rayY) {
		int key = index(x + Math.max(0, dx), z + Math.max(0, dz), dx == 0);
		if (key < 0 || tops[key] == Integer.MAX_VALUE || !(rayY < tops[key])) return false;
		cleared++;
		return true;
	}
}
