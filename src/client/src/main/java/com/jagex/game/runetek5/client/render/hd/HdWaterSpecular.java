package com.jagex.game.runetek5.client.render.hd;

/** Sun or moon reflection path on rippled outdoor water. */
final class HdWaterSpecular {
	static final float SUN_STRENGTH = 1.0F;
	/** Moonlight is dim, so the cool reflection path gets a brightness boost. */
	static final float MOON_STRENGTH = 2.2F;
	static final HdWaterSpecular NONE = new HdWaterSpecular(0F, 0F);

	final float sun;
	final float moon;

	private HdWaterSpecular(float sun, float moon) {
		this.sun = sun;
		this.moon = moon;
	}

	/**
	 * Chooses sun or moon mode once per scene. Moonlight needs the custom sky pass;
	 * scenes with a native skybox keep the sun path only.
	 */
	static HdWaterSpecular select(HdSettings settings, HdEnvironment environment, boolean customBackground,
			boolean skyAvailable) {
		if (settings == null || environment == null || !settings.isEnabled() || !settings.isWater()
				|| !settings.waterSpecular || environment.getKind() != HdEnvironment.Kind.OUTDOOR
				|| environment.getSunY() <= 0F || settings.getSunStrength() <= 0) {
			return NONE;
		}
		if (settings.sky == HdSettings.Sky.MOONLIGHT) {
			if (!skyAvailable || !HdSky.eligible(settings.sky, environment.getKind(), customBackground)) {
				return NONE;
			}
			return new HdWaterSpecular(0F, MOON_STRENGTH);
		}
		return new HdWaterSpecular(SUN_STRENGTH, 0F);
	}

	void apply(HdProgram program) {
		program.setWaterSpecular(this);
	}
}
