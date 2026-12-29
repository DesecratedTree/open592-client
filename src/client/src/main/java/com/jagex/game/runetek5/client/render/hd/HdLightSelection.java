package com.jagex.game.runetek5.client.render.hd;

/** Fixed-size shortlist and independently fading shader slots for one source plane. */
final class HdLightSelection {
	static final int NATIVE = 0, OBJECT = 1, EFFECT = 2, PROJECTILE = 3;
	private static final int LIMIT = HdPointLights.MAX_LIGHTS, STRIDE = HdPointLights.SCENE_LIGHT_FLOATS;
	// Keep a travelling projectile ahead of nearby static lights for the whole flight.
	private static final int PROJECTILE_BONUS = 24 * 128;
	static final class Light {
		Object source;
		int part, kind, x, y, z, colour, radius;
		float intensity, score, gain;
		boolean selected;

		void set(Object source, int part, int kind, int x, int y, int z, int colour, float intensity, int radius, float score) {
			this.source = source;
			this.part = part;
			this.kind = kind;
			this.x = x;
			this.y = y;
			this.z = z;
			this.colour = colour;
			this.intensity = intensity;
			this.radius = radius;
			this.score = score;
		}

		void write(float[] raw, int i, float gain) {
			raw[i] = x;
			raw[i + 1] = y;
			raw[i + 2] = z;
			float scale = gain * intensity / 255F;
			raw[i + 3] = (colour >> 16 & 255) * scale;
			raw[i + 4] = (colour >> 8 & 255) * scale;
			raw[i + 5] = (colour & 255) * scale;
			raw[i + 6] = radius;
		}
	}

	private final Light[] candidates = new Light[LIMIT];
	final Light[] slots = new Light[LIMIT];
	final float[] raw = new float[STRIDE * LIMIT];
	private int count, x, y, z;
	int offered, overlaps;
	private boolean initial = true;
	int objects, effects, fading;

	HdLightSelection() {
		for (int i = 0; i < LIMIT; i++) {
			candidates[i] = new Light();
			slots[i] = new Light();
		}
	}

	void reset() {
		initial = true;
		for (Light slot : slots) slot.source = null;
		begin(0, 0, 0);
	}

	void begin(int x, int y, int z) {
		this.x = x;
		this.y = y;
		this.z = z;
		for (Light candidate : candidates) candidate.source = null;
		overlaps = offered = count = 0;
	}

	private Light find(Object source, int part) {
		for (Light slot : slots) {
			if (source == null ? slot.source == null : slot.source == source && slot.part == part) return slot;
		}
		return null;
	}

	void offer(Object source, int kind, int lx, int ly, int lz, int rgb, float intensity, int radius) {
		offer(source, 0, kind, lx, ly, lz, rgb, intensity, radius);
	}

	void offer(Object source, int part, int kind, int lx, int ly, int lz, int rgb, float intensity, int radius) {
		if (source == null || radius <= 0 || !(intensity > 0) || !Float.isFinite(intensity) || (rgb & 0xffffff) == 0) return;
		float dx = (float) lx - x, dy = (float) ly - y, dz = (float) lz - z;
		float distance = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
		// Prefer volumes covering the player. A half-tile margin prevents
		// fourth-place churn. Projectiles stay visible as they travel away.
		int bonus = kind == PROJECTILE ? PROJECTILE_BONUS : kind == EFFECT ? 256 : 0;
		float score = distance - radius - (find(source, part) == null ? 0 : 64) - bonus;
		for (int i = 0; i < count; i++) {
			Light other = candidates[i];
			if (other.source == source && other.part == part) return;
			// Multiple copies of the same cast or decoration can share an origin.
			// Keep distinct colours and native light-mask entries independent.
			if (kind != NATIVE && kind == other.kind && rgb == other.colour && radius == other.radius
					&& lx == other.x && ly == other.y && lz == other.z) return;
		}
		// Native map lights are collected after decorative emitters. A lamp
		// with its own map light must not consume two slots or double its flux.
		if (kind == NATIVE) {
			for (int i = count - 1; i >= 0; i--) {
				Light other = candidates[i];
				if (other.kind != OBJECT || !sameLamp(other, lx, ly, lz)) continue;
				System.arraycopy(candidates, i + 1, candidates, i, count - i - 1);
				candidates[--count] = other;
				overlaps++;
			}
			for (Light slot : slots) {
				if (slot.source != null && slot.kind == OBJECT && sameLamp(slot, lx, ly, lz)) slot.source = null;
			}
		}
		offered++;
		int index = count;
		while (index > 0 && candidates[index - 1].score > score) index--;
		if (index == LIMIT) return;
		Light next = candidates[Math.min(count, LIMIT - 1)];
		if (count < LIMIT) count++;
		System.arraycopy(candidates, index, candidates, index + 1, count - index - 1);
		candidates[index] = next;
		next.set(source, part, kind, lx, ly, lz, rgb, intensity, radius, score);
	}

	static boolean sameLamp(Light object, float x, float y, float z) {
		float dx = x - object.x, dz = z - object.z;
		return (object.x >> 7) == ((int) x >> 7) && (object.z >> 7) == ((int) z >> 7)
				&& dx * dx + dz * dz <= 64 * 64 && Math.abs(y - object.y) <= 128;
	}

	HdPointLights finish(int elapsed) {
		return HdPointLights.select(raw, finishRaw(elapsed), LIMIT);
	}

	// Atlas packing consumes this scratch buffer before the next begin().
	int finishRaw(int elapsed) {
		int dt = Math.max(0, Math.min(50, elapsed));
		for (Light slot : slots) slot.selected = false;
		for (int i = 0; i < count; i++) {
			Light slot = find(candidates[i].source, candidates[i].part);
			if (slot != null) slot.selected = true;
		}
		for (Light slot : slots) {
			if (slot.source == null || slot.selected) continue;
			slot.gain = Math.max(0, slot.gain - dt / 120F);
			if (slot.gain < 0.00001F) slot.gain = 0;
			if (slot.gain == 0) slot.source = null;
		}
		for (int i = 0; i < count; i++) {
			Light light = candidates[i];
			Light slot = find(light.source, light.part);
			if (slot == null) {
				slot = find(null, 0);
				if (slot == null) continue;
				slot.gain = initial ? 1 : 0;
			}
			slot.set(light.source, light.part, light.kind, light.x, light.y, light.z, light.colour, light.intensity, light.radius, light.score);
			slot.gain = Math.min(1, slot.gain + dt / (light.kind == EFFECT || light.kind == PROJECTILE ? 40F : 160F));
		}
		initial = false;
		int n = 0;
		objects = effects = fading = 0;
		for (Light slot : slots) {
			if (slot.source == null || slot.gain <= 0) continue;
			slot.write(raw, n++ * STRIDE, slot.gain);
			if (slot.kind == OBJECT) objects++;
			if (slot.kind == EFFECT || slot.kind == PROJECTILE) effects++;
			if (slot.gain < 1) fading++;
		}
		return n;
	}

	// Keep native per-model assignments. Only add emitters intersecting
	// this model's bounds, in the remaining hardware slots.
	HdPointLights model(float[] target, int used, float mx, float my, float mz, int radius) {
		return model(target, used, mx, my, mz, radius, null);
	}

	HdPointLights model(float[] target, int used, float mx, float my, float mz, int radius, HdLightWalls walls) {
		HdModelLights model = new HdModelLights();
		model.begin(target, used, mx, my, mz, radius, walls);
		model.add(this, 1);
		return model.finish();
	}
}
