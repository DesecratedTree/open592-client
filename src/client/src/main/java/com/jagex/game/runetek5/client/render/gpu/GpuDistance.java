package com.jagex.game.runetek5.client.render.gpu;

import com.jagex.game.runetek5.client.camera.CameraEasing;
import com.jagex.game.runetek5.client.camera.FogDistance;

/** Tile units in the GPU config, with the vanilla wheel direction and easing. */
final class GpuDistance {
	private int current, target;

	static int wheel(int tiles, int notches, int base) {
		int max = Math.min(184, FogDistance.maxTileRadius(base));
		if (notches == 0 || max < 1) return tiles;
		int step = Math.max(1, Math.round(base * (float) FogDistance.STEP_PER_NOTCH / FogDistance.FOG_STOCK));
		return (int) Math.max(1L, Math.min(max, Math.min(max, tiles) + (long) step * notches));
	}

	void configure(int tiles, boolean starting) {
		target = tiles;
		if (starting) current = tiles;
	}

	boolean step(int delta) {
		int previous = current;
		current = CameraEasing.stepTowards(current, target, delta);
		return previous != current;
	}

	int radius(int maximum) {
		return Math.min(maximum, current);
	}
}
