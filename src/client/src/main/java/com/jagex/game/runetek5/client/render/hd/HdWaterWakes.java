package com.jagex.game.runetek5.client.render.hd;

import java.util.ArrayList;
import java.util.IdentityHashMap;

/** Actor draws follow terrain, so the next water pass sees their new ripples. */
final class HdWaterWakes {
	static final int LIMIT = 12;
	static final int LIFETIME = 1250;
	private static final int SPACING = 40;
	private static final int GAP = 250;

	private static final class Track {
		int x, z, level;
		float carry;
		long last;
	}

	private final IdentityHashMap<Object, Track> tracks = new IdentityHashMap<>();
	private final ArrayList<HdWaterLevels> layers = new ArrayList<>();
	private final float[] x = new float[LIMIT], z = new float[LIMIT];
	private final int[] level = new int[LIMIT];
	private final long[] born = new long[LIMIT];
	private long now;
	private int head, count;

	void clear() {
		layers.clear();
		tracks.clear();
		head = count = 0;
	}

	void begin(long millis) {
		if (millis < now) clear();
		now = millis;
		layers.clear();
		if (!tracks.isEmpty()) tracks.values().removeIf(track -> now - track.last > GAP);
		while (count > 0 && now - born[head] >= LIFETIME) {
			head = (head + 1) % LIMIT;
			count--;
		}
	}

	void water(HdWaterLevels layer) {
		if (layer != null && !layers.contains(layer)) layers.add(layer);
	}

	void observe(Object actor, int px, int py, int pz) {
		int height = HdWaterLevels.NONE;
		for (int i = 0; i < layers.size(); i++) {
			int surface = layers.get(i).heightAt(px, pz);
			// Down is positive. Allow a small step above water or waist-deep wading.
			if (surface != HdWaterLevels.NONE && py >= surface - 8 && py <= surface + 96) {
				height = surface;
				break;
			}
		}
		if (height == HdWaterLevels.NONE) {
			tracks.remove(actor);
			return;
		}
		Track track = tracks.get(actor);
		if (track == null) {
			track = new Track();
			tracks.put(actor, track);
		} else {
			float dx = px - track.x, dz = pz - track.z;
			float distance = (float) Math.sqrt(dx * dx + dz * dz);
			if (height != track.level || distance > 128) {
				track.carry = 0;
			} else if (distance > 0) {
				// Emit by distance, not render frequency. Interpolate across long frames.
				for (float d = SPACING - track.carry; d <= distance; d += SPACING) {
					int slot = (head + count) % LIMIT;
					if (count == LIMIT) head = (head + 1) % LIMIT;
					else count++;
					x[slot] = track.x + dx * (d / distance);
					z[slot] = track.z + dz * (d / distance);
					level[slot] = height;
					born[slot] = now;
				}
				track.carry = (track.carry + distance) % SPACING;
			}
		}
		track.x = px;
		track.z = pz;
		track.level = height;
		track.last = now;
	}

	int size() {
		return count;
	}

	void upload(HdProgram program, int[] locations) {
		for (int i = 0; i < count; i++) {
			int slot = (head + i) % LIMIT;
			program.uniform4f(locations[i], x[slot], level[slot], z[slot], (now - born[slot]) / (float) LIFETIME);
		}
	}
}
