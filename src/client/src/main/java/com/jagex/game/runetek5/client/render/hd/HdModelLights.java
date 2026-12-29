package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.client.render.hd.HdLightSelection.Light;

/** Reusable scratch for one model. Preserve native slots, then combine shared emitters by identity. */
final class HdModelLights {
	private static final int STRIDE = HdPointLights.SCENE_LIGHT_FLOATS;
	private final Light[] sources = new Light[4 * HdPointLights.MAX_LIGHTS];
	private final float[] weights = new float[sources.length];
	private int count, nativeCount;
	private final float[] previous = new float[STRIDE * HdPointLights.MAX_LIGHTS];
	private HdPointLights snapshot = HdPointLights.NONE;
	private int previousCount;
	int reuses;
	private float x, y, z;
	private int radius;
	private float[] raw;
	private HdLightWalls walls;

	void begin(float[] raw, int used, float x, float y, float z, int radius, HdLightWalls walls) {
		this.raw = raw;
		this.x = x;
		this.y = y;
		this.z = z;
		this.radius = Math.max(0, radius);
		this.walls = walls;
		count = nativeCount = 0;
		for (int i = 0; i < used; i++) {
			int off = i * STRIDE;
			if (blocked(raw[off], raw[off + 1], raw[off + 2])) continue;
			if (nativeCount != i) System.arraycopy(raw, off, raw, nativeCount * STRIDE, STRIDE);
			nativeCount++;
		}
	}

	private boolean blocked(float lx, float ly, float lz) {
		return walls != null && walls.blocked((int) lx >> 7, (int) lz >> 7, (int) x >> 7, (int) z >> 7, ly, y);
	}

	void add(HdLightSelection zone, float weight) {
		if (weight <= 0 || nativeCount >= HdPointLights.MAX_LIGHTS) return;
		next: for (Light slot : zone.slots) {
			if (slot.source == null || slot.kind == HdLightSelection.NATIVE || slot.gain <= 0) continue;
			for (int i = 0; i < count; i++) {
				if (sources[i].source == slot.source && sources[i].part == slot.part) {
					weights[i] += weight * slot.gain;
					continue next;
				}
			}
			if (slot.kind == HdLightSelection.OBJECT) {
				for (int i = 0; i < nativeCount * STRIDE; i += STRIDE)
					if (raw[i + 6] > 0 && HdLightSelection.sameLamp(slot, raw[i], raw[i + 1], raw[i + 2])) continue next;
			}
			float dx = slot.x - x, dy = slot.y - y, dz = slot.z - z, reach = slot.radius + radius;
			if (dx * dx + dy * dy + dz * dz >= reach * reach || blocked(slot.x, slot.y, slot.z)) continue;
			sources[count] = slot;
			weights[count++] = weight * slot.gain;
		}
	}

	HdPointLights finish() {
		int used = nativeCount;
		while (used < HdPointLights.MAX_LIGHTS) {
			int best = -1;
			for (int i = 0; i < count; i++) {
				if (weights[i] > 0 && (best < 0 || weights[i] > weights[best])) best = i;
			}
			if (best < 0) break;
			sources[best].write(raw, used++ * STRIDE, weights[best]);
			weights[best] = 0;
		}
		if (used == 0) return HdPointLights.NONE;
		// Adjacent models often share the same native assignments. Comparing
		// all packed fields also catches flicker, motion and changing weights.
		int length = used * STRIDE;
		if (previousCount == used) {
			int i = 0;
			while (i < length && previous[i] == raw[i]) i++;
			if (i == length) {
				reuses++;
				return snapshot;
			}
		}
		previousCount = used;
		System.arraycopy(raw, 0, previous, 0, length);
		return snapshot = HdPointLights.select(raw, used, HdPointLights.MAX_LIGHTS);
	}
}
