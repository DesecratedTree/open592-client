package com.jagex.game.runetek5.client.render.hd;

/** Caustics need a refracted floor sample and outdoor sunlight. */
final class HdCaustics {
	private HdCaustics() {
	}

	static float strength(HdSettings settings, HdEnvironment environment, boolean flat, boolean captured) {
		if (!captured || flat || !settings.isEnabled() || !settings.isWater() || settings.caustics == 0
				|| settings.getSunStrength() == 0 || environment == null
				|| environment.getKind() != HdEnvironment.Kind.OUTDOOR || environment.getSunY() <= 0) return 0;
		return settings.caustics * 0.01f;
	}
}
