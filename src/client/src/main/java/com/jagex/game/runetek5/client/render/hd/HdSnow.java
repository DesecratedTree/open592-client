package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;

/** Session-local fresh snow. Winter ground cover is a separate, permanent base. */
final class HdSnow {
	private static final int BUILD_MS = 45000;
	private static final int MELT_MS = 60000;
	private long previous = -1;
	private double depth;
	float visible;

	void begin(long millis, HdEnvironment.Kind kind, int snowfall, int rain) {
		long elapsed = previous < 0 ? 0 : Math.max(0, Math.min(1000, millis - previous));
		previous = millis;
		if (kind != HdEnvironment.Kind.OUTDOOR) {
			visible = 0;
			return;
		}
		if (snowfall > 0) {
			depth = Math.min(1, depth + elapsed * (snowfall / 100.0) / BUILD_MS);
		} else {
			depth = Math.max(0, depth - elapsed * (1 + rain * 0.03) / MELT_MS);
		}
		if (depth < 1e-9) depth = 0;
		visible = (float) depth;
	}

	// Only called for opaque ground already accepted by the terrain or mirror pass.
	static float capacity(int id, HdGroundTextures.Material replacement, boolean dirt) {
		float known = HdSeasonTheme.WINTER.snowCover(id, replacement, dirt);
		return known > 0 ? known : 0.80f;
	}

	static boolean acceptsScenery(GlToolkit gl, int id, boolean hasUv) {
		if (id < 0) return true;
		if (!hasUv || gl.materialProvider == null) return false;
		MaterialType material = gl.materialProvider.getMetrics(id);
		return material != null && material.aByte89 == 0
				&& !HdTerrainMaterial.isAnimated(material.aByte91, material.aByte93);
	}

	static float sceneryDepth(HdSeasonTheme season, float fresh) {
		return season == HdSeasonTheme.WINTER ? 0.75f + 0.25f * fresh : fresh;
	}

	void clear() {
		previous = -1;
		depth = visible = 0;
	}
}
