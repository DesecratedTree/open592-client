package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.scene.CollisionMap;

/** Tile-centre line of sight using the directional projectile flags in CollisionMap.method4845. */
final class HdLightWalls {
	final HdWallHeights heights = new HdWallHeights();
	private int[][] flags, chunks;
	private int baseX, baseZ;

	boolean instanced() {
		return chunks != null;
	}

	void set(CollisionMap map) {
		set(map, null);
	}

	void set(CollisionMap map, int[][] chunks) {
		this.chunks = chunks;
		flags = map == null ? null : map.collisionFlags;
		baseX = map == null ? 0 : map.anInt6230;
		baseZ = map == null ? 0 : map.anInt6235;
	}

	boolean blocked(int x, int z, int endX, int endZ) {
		return blocked(x, z, endX, endZ, Float.NaN, Float.NaN);
	}

	boolean blocked(int x, int z, int endX, int endZ, float fromY, float toY) {
		return (flags != null || chunks != null) && trace(flags, x - baseX, z - baseZ, endX - baseX, endZ - baseZ,
				chunks, baseX, baseZ, heights, fromY, toY);
	}

	private static int at(int[][] flags, int x, int z) {
		return flags == null || x < 0 || x >= flags.length || flags[x] == null || z < 0 || z >= flags[x].length ? 0 : flags[x][z];
	}

	private static boolean edge(int[][] flags, int x, int z, int dx, int dz) {
		int from = at(flags, x, z), to = at(flags, x + dx, z + dz);
		if (dx > 0) return (from & 4096) != 0 || (to & 65536) != 0;
		if (dx < 0) return (from & 65536) != 0 || (to & 4096) != 0;
		if (dz > 0) return (from & 1024) != 0 || (to & 16384) != 0;
		return (from & 16384) != 0 || (to & 1024) != 0;
	}

	static boolean blocked(int[][] flags, int x, int z, int endX, int endZ) {
		return trace(flags, x, z, endX, endZ, null, 0, 0, null, 0, 0);
	}

	private static boolean missing(int[][] chunks, int x, int z) {
		return chunks != null && (x < 0 || x >= chunks.length || chunks[x] == null
				|| z < 0 || z >= chunks[x].length || chunks[x][z] == -1);
	}

	private static boolean trace(int[][] flags, int x, int z, int endX, int endZ, int[][] chunks, int baseX, int baseZ,
			HdWallHeights heights, float fromY, float toY) {
		int startX = x, startZ = z;
		if (missing(chunks, (x + baseX) >> 3, (z + baseZ) >> 3)) return true;
		int dx = Integer.compare(endX, x), dz = Integer.compare(endZ, z);
		int width = Math.abs(endX - x), depth = Math.abs(endZ - z);
		int nextX = depth, nextZ = width;
		while (x != endX || z != endZ) {
			if (nextX == nextZ) {
				int forward = dx > 0 ? (dz > 0 ? 2048 : 8192) : (dz > 0 ? 512 : 32768);
				int reverse = dx > 0 ? (dz > 0 ? 32768 : 512) : (dz > 0 ? 8192 : 2048);
				if ((at(flags, x, z) & forward) != 0 || (at(flags, x + dx, z + dz) & reverse) != 0) return true;
				// A corner is sealed only when both routes around it are closed.
				if ((edge(flags, x, z, dx, 0) || edge(flags, x + dx, z, 0, dz))
						&& (edge(flags, x, z, 0, dz) || edge(flags, x, z + dz, dx, 0))) return true;
				x += dx;
				z += dz;
				nextX += 2 * depth;
				nextZ += 2 * width;
			} else if (nextX < nextZ) {
				if (edge(flags, x, z, dx, 0) && (heights == null || !heights.clears(x + baseX, z + baseZ, dx, 0,
						fromY + (toY - fromY) * ((Math.abs(x - startX) + .5F) / width)))) return true;
				x += dx;
				nextX += 2 * depth;
			} else {
				if (edge(flags, x, z, 0, dz) && (heights == null || !heights.clears(x + baseX, z + baseZ, 0, dz,
						fromY + (toY - fromY) * ((Math.abs(z - startZ) + .5F) / depth)))) return true;
				z += dz;
				nextZ += 2 * width;
			}
			if (missing(chunks, (x + baseX) >> 3, (z + baseZ) >> 3)) return true;
			// Projectile-solid scenery blocks transmission through its footprint.
			// Allow the source and receiver themselves to occupy solid objects.
			if ((x != endX || z != endZ) && (at(flags, x, z) & 0x20000) != 0) return true;
		}
		return false;
	}
}
