package com.jagex.game.runetek5.client.render.gpu;

import java.nio.IntBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.PointerBuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

/** Fixed byte ranges in one unsigned-short element buffer, in legacy zone order. */
final class GpuZoneRanges {
	private final int[] starts;
	private final IntBuffer counts;
	private final PointerBuffer offsets;
	private int total;

	GpuZoneRanges(GpuTerrain terrain, int[] masks, short[][] vertices) {
		int zones = terrain.zoneCount();
		starts = new int[zones + 1];
		for (int tile = 0; tile < masks.length; tile++) {
			int mask = masks[tile];
			if (mask == 0 || vertices[tile] == null) continue;
			// Match GlGroundLayer.buildIndices, including Java's wrapping bit shifts.
			int triangles = vertices[tile].length / 3;
			int selected = triangles / 32 * Integer.bitCount(mask);
			selected += Integer.bitCount(mask & ((1 << (triangles & 31)) - 1));
			starts[terrain.zoneOf(tile) + 1] += selected * 6;
		}
		for (int i = 1; i <= zones; i++) starts[i] += starts[i - 1];
		counts = BufferUtils.createIntBuffer(zones);
		offsets = BufferUtils.createPointerBuffer(zones);
	}

	int bytes() { return starts[starts.length - 1]; }
	int start(int zone) { return starts[zone]; }
	int total() { return total; }
	int runs() { return counts.remaining(); }
	int count(int run) { return counts.get(run); }
	long offset(int run) { return offsets.get(run); }

	/** Rebuild commands only when visibility changes. Never draw stale tails or empty slots. */
	void prepare(int[] lengths) {
		counts.clear();
		offsets.clear();
		total = 0;
		int end = -1;
		for (int z = 0; z < lengths.length; z++) {
			int length = lengths[z];
			if (length == 0) continue;
			if (length < 0 || length % 6 != 0 || length > starts[z + 1] - starts[z]) {
				throw new IllegalArgumentException("Invalid terrain range for zone " + z);
			}
			if (starts[z] == end) {
				int last = counts.position() - 1;
				counts.put(last, counts.get(last) + length / 2);
			} else {
				offsets.put(starts[z]);
				counts.put(length / 2);
			}
			total += length / 2;
			end = starts[z] + length;
		}
		counts.flip();
		offsets.flip();
	}

	void draw() {
		if (runs() == 0) return;
		if (runs() == 1) {
			GL11.glDrawElements(GL11.GL_TRIANGLES, total, GL11.GL_UNSIGNED_SHORT, offset(0));
		} else {
			GL14.glMultiDrawElements(GL11.GL_TRIANGLES, counts, GL11.GL_UNSIGNED_SHORT, offsets);
		}
		GpuController.rangeDraw(runs());
	}
}
