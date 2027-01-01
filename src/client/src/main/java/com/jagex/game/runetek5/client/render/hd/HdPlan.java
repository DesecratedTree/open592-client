package com.jagex.game.runetek5.client.render.hd;

/**
 * Pure gating result: which requested features can run on the current context.
 *
 * <p>Disabled requests always produce {@link #NONE}; a capability failure only
 * turns off the affected effect, never the whole renderer.</p>
 */
public final class HdPlan {

	// Terrain, models, bounded native point lights, water and the directional
	// depth-map shadow pass are implemented.
	private static final boolean TERRAIN_IMPLEMENTED = true;
	private static final boolean MODELS_IMPLEMENTED = true;
	private static final boolean WATER_IMPLEMENTED = true;
	private static final boolean SHADOWS_IMPLEMENTED = true;
	private static final boolean LIGHTS_IMPLEMENTED = true;

	public static final HdPlan NONE = new HdPlan(false, false, false, false, false, false, false, false, false);

	private final boolean terrain;

	private final boolean models;

	private final boolean water;

	private final boolean shadows;

	private final boolean lights;
	private final boolean post;
	private final boolean sky;
	private final boolean fog;
	private final boolean rain;

	private HdPlan(boolean terrain, boolean models, boolean water, boolean shadows, boolean lights, boolean post, boolean sky, boolean fog, boolean rain) {
		this.rain = rain;
		this.fog = fog;
		this.sky = sky;
		this.post = post;
		this.terrain = terrain;
		this.models = models;
		this.water = water;
		this.shadows = shadows;
		this.lights = lights;
	}

	public static HdPlan plan(HdSettings settings, HdCapabilities capabilities) {
		if (settings == null || capabilities == null || !settings.isEnabled()) {
			return NONE;
		}
		boolean terrain = TERRAIN_IMPLEMENTED && settings.isTerrainShading()
				&& capabilities.supports(HdFeature.TERRAIN);
		boolean models = MODELS_IMPLEMENTED && settings.isModelShading()
				&& capabilities.supports(HdFeature.MODELS);
		boolean water = WATER_IMPLEMENTED && settings.isWater()
				&& capabilities.supports(HdFeature.WATER);
		boolean shadows = SHADOWS_IMPLEMENTED && settings.isShadows()
				&& capabilities.supports(HdFeature.SHADOWS) && (terrain || models);
		boolean lights = LIGHTS_IMPLEMENTED && settings.usePointLights()
				&& capabilities.supports(HdFeature.LIGHTS) && (terrain || models || water);
		boolean post = settings.postProcessing(shadows) && capabilities.supportsGpuShaders()
				&& capabilities.getMajorVersion() >= 3 && capabilities.isFramebufferObject();
		boolean sky = settings.sky != HdSettings.Sky.NATIVE && capabilities.supportsGpuShaders();
		return new HdPlan(terrain, models, water, shadows, lights, post, sky,
				settings.fogColor != HdSettings.NATIVE_FOG, settings.rain > 0 && capabilities.supportsGpuShaders());
	}

	boolean isRain() {
		return rain;
	}

	HdPlan withoutRain() {
		return new HdPlan(terrain, models, water, shadows, lights, post, sky, fog, false);
	}

	boolean isSky() {
		return sky;
	}

	HdPlan withoutSky() {
		return new HdPlan(terrain, models, water, shadows, lights, post, false, fog, rain);
	}

	public boolean isTerrain() {
		return this.terrain;
	}

	public boolean isModels() {
		return this.models;
	}

	HdPlan withoutWater() {
		return new HdPlan(terrain, models, false, shadows, lights && (terrain || models), post, sky, fog, rain);
	}

	public boolean isWater() {
		return this.water;
	}

	public boolean isShadows() {
		return this.shadows;
	}

	public boolean isLights() {
		return this.lights;
	}

	/** Same plan with the directional shadow pass turned off. */
	public HdPlan withoutShadows() {
		if (!this.shadows) {
			return this;
		}
		return new HdPlan(this.terrain, this.models, this.water, false, this.lights, post, sky, fog, rain);
	}

	boolean postProcessing() {
		return post;
	}

	HdPlan withoutPost() {
		return new HdPlan(terrain, models, water, shadows, lights, false, sky, fog, rain);
	}

	public boolean isAnyEnabled() {
		return this.terrain || this.models || this.water || this.shadows || this.lights || post || sky || fog || rain;
	}

	public String describe() {
		StringBuilder builder = new StringBuilder();
		append(builder, "terrain", this.terrain);
		append(builder, "models", this.models);
		append(builder, "water", this.water);
		append(builder, "shadows", this.shadows);
		append(builder, "lights", this.lights);
		append(builder, "post", post);
		append(builder, "sky", sky);
		append(builder, "fog", fog);
		append(builder, "rain", rain);
		return builder.toString();
	}

	private static void append(StringBuilder builder, String name, boolean enabled) {
		if (!enabled) {
			return;
		}
		if (builder.length() > 0) {
			builder.append(',');
		}
		builder.append(name);
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof HdPlan)) {
			return false;
		}
		HdPlan that = (HdPlan) other;
		return this.terrain == that.terrain
				&& this.models == that.models
				&& this.water == that.water
				&& this.shadows == that.shadows
				&& this.lights == that.lights
				&& this.post == that.post
				&& sky == that.sky && fog == that.fog && rain == that.rain;
	}

	@Override
	public int hashCode() {
		int result = this.terrain ? 1 : 0;
		result = 31 * result + (this.models ? 1 : 0);
		result = 31 * result + (this.water ? 1 : 0);
		result = 31 * result + (this.shadows ? 1 : 0);
		result = 31 * result + (this.lights ? 1 : 0);
		result = 31 * result + (post ? 1 : 0);
		result = 31 * result + (sky ? 1 : 0);
		result = 31 * result + (fog ? 1 : 0);
		return 31 * result + (rain ? 1 : 0);
	}

	@Override
	public String toString() {
		return "HdPlan{" + this.describe() + "}";
	}
}
