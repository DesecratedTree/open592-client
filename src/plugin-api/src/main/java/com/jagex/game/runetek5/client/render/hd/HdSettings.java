package com.jagex.game.runetek5.client.render.hd;

/**
 * Immutable 117 HD settings requested by the plugin.
 *
 * <p>Requests are immutable so the plugin thread can publish them without a
 * lock; the render thread copies the values into the active plan at the next
 * frame boundary.</p>
 */
public final class HdSettings {

	/** Lower-resolution bloom and a smaller shadow budget on slower hardware. */
	public enum Quality {
		PERFORMANCE(8, 128), BALANCED(4, 640), HIGH(2, 1024);

		public final int bloomDivisor;
		public final int casterBudget;

		Quality(int bloomDivisor, int casterBudget) {
			this.bloomDivisor = bloomDivisor;
			this.casterBudget = casterBudget;
		}
	}

	public enum Sky { NATIVE, CLEAR, CLOUDY, SUNSET, MOONLIGHT }

	public enum SeasonalTheme { SUMMER, AUTUMN, WINTER, AUTOMATIC }

	public enum SeasonalHemisphere { NORTHERN, SOUTHERN }

	public final Sky sky;
	public final SeasonalTheme seasonalTheme;
	public final SeasonalHemisphere seasonalHemisphere;
	/** Unset overrides retain native region transitions. All RGB values including white are valid. */
	public static final int NATIVE_FOG = -1;
	public final int fogColor;
	public final int groundMist;
	public final int cloudShadows;
	public final int rain;
	public final int snowfall;
	public final int caustics;
	public final int lightning;
	public final boolean waterSpecular;

	public enum PointLights { FOLLOW_SHADOWS, ON, OFF }

	public final PointLights pointLights;
	public final int pointLightStrength;
	public final boolean groundTextures;
	public final boolean bloom;
	public final boolean colorGrading;
	public final boolean fxaa;
	public final int ambientOcclusion;
	public final int depthOfField;
	public final int brightness;
	public final int saturation;
	public final int contrast;
	public final int volumetricSunlight;
	public final Quality quality;

	public static final int MIN_BRIGHTNESS = 25;
	public static final int MAX_BRIGHTNESS = 400;
	public static final int MIN_SATURATION = 0;
	public static final int MAX_SATURATION = 200;
	public static final int MIN_CONTRAST = 0;
	public static final int MAX_CONTRAST = 200;

	public static final int MIN_PERCENT = 0;

	public static final int MAX_PERCENT = 200;

	public static final HdSettings DISABLED = new HdSettings(false, true, false, false, false, 100, 100);

	private final boolean enabled;

	private final boolean terrainShading;

	private final boolean modelShading;

	private final boolean water;

	private final boolean shadows;

	private final int sunStrength;

	private final int ambientStrength;

	public HdSettings(boolean enabled, boolean terrainShading, boolean modelShading, boolean water,
			boolean shadows, int sunStrength, int ambientStrength) {
		this(enabled, terrainShading, modelShading, water, shadows, sunStrength, ambientStrength,
				false, false, false, false, Quality.BALANCED);
	}

	public HdSettings(boolean enabled, boolean terrainShading, boolean modelShading, boolean water,
			boolean shadows, int sunStrength, int ambientStrength, boolean groundTextures,
			boolean bloom, boolean colorGrading, boolean fxaa, Quality quality) {
		this(enabled, terrainShading, modelShading, water, shadows, sunStrength, ambientStrength,
				groundTextures, bloom, colorGrading, fxaa, quality, PointLights.FOLLOW_SHADOWS, 100);
	}

	public HdSettings(boolean enabled, boolean terrainShading, boolean modelShading, boolean water,
			boolean shadows, int sunStrength, int ambientStrength, boolean groundTextures,
			boolean bloom, boolean colorGrading, boolean fxaa, Quality quality,
			PointLights pointLights, int pointLightStrength) {
		this(enabled, terrainShading, modelShading, water, shadows, sunStrength, ambientStrength,
				groundTextures, bloom, colorGrading, fxaa, quality, pointLights, pointLightStrength, 0);
	}

	public HdSettings(boolean enabled, boolean terrainShading, boolean modelShading, boolean water,
			boolean shadows, int sunStrength, int ambientStrength, boolean groundTextures,
			boolean bloom, boolean colorGrading, boolean fxaa, Quality quality,
			PointLights pointLights, int pointLightStrength, int ambientOcclusion) {
		this(enabled, terrainShading, modelShading, water, shadows, sunStrength, ambientStrength,
				groundTextures, bloom, colorGrading, fxaa, quality, pointLights, pointLightStrength, ambientOcclusion, 0);
	}

	public HdSettings(boolean enabled, boolean terrainShading, boolean modelShading, boolean water,
			boolean shadows, int sunStrength, int ambientStrength, boolean groundTextures,
			boolean bloom, boolean colorGrading, boolean fxaa, Quality quality,
			PointLights pointLights, int pointLightStrength, int ambientOcclusion, int volumetricSunlight) {
		this(enabled, terrainShading, modelShading, water, shadows, sunStrength, ambientStrength,
				groundTextures, bloom, colorGrading, fxaa, quality, pointLights, pointLightStrength,
				ambientOcclusion, volumetricSunlight, Sky.NATIVE);
	}

	public HdSettings(boolean enabled, boolean terrainShading, boolean modelShading, boolean water,
			boolean shadows, int sunStrength, int ambientStrength, boolean groundTextures,
			boolean bloom, boolean colorGrading, boolean fxaa, Quality quality,
			PointLights pointLights, int pointLightStrength, int ambientOcclusion, int volumetricSunlight, Sky sky) {
		this(enabled, terrainShading, modelShading, water, shadows, sunStrength, ambientStrength,
				groundTextures, bloom, colorGrading, fxaa, quality, pointLights, pointLightStrength,
				ambientOcclusion, volumetricSunlight, sky, NATIVE_FOG, 0);
	}

	public HdSettings(boolean enabled, boolean terrainShading, boolean modelShading, boolean water,
			boolean shadows, int sunStrength, int ambientStrength, boolean groundTextures,
			boolean bloom, boolean colorGrading, boolean fxaa, Quality quality,
			PointLights pointLights, int pointLightStrength, int ambientOcclusion, int volumetricSunlight, Sky sky,
			int fogColor, int groundMist) {
		this(enabled, terrainShading, modelShading, water, shadows, sunStrength, ambientStrength,
				groundTextures, bloom, colorGrading, fxaa, quality, pointLights, pointLightStrength,
				ambientOcclusion, volumetricSunlight, sky, fogColor, groundMist, 0);
	}

	public HdSettings(boolean enabled, boolean terrainShading, boolean modelShading, boolean water,
			boolean shadows, int sunStrength, int ambientStrength, boolean groundTextures,
			boolean bloom, boolean colorGrading, boolean fxaa, Quality quality,
			PointLights pointLights, int pointLightStrength, int ambientOcclusion, int volumetricSunlight, Sky sky,
			int fogColor, int groundMist, int cloudShadows) {
		this(enabled, terrainShading, modelShading, water, shadows, sunStrength, ambientStrength,
				groundTextures, bloom, colorGrading, fxaa, quality, pointLights, pointLightStrength,
				ambientOcclusion, volumetricSunlight, sky, fogColor, groundMist, cloudShadows, 0);
	}

	public HdSettings(boolean enabled, boolean terrainShading, boolean modelShading, boolean water,
			boolean shadows, int sunStrength, int ambientStrength, boolean groundTextures,
			boolean bloom, boolean colorGrading, boolean fxaa, Quality quality,
			PointLights pointLights, int pointLightStrength, int ambientOcclusion, int volumetricSunlight, Sky sky,
			int fogColor, int groundMist, int cloudShadows, int rain) {
		this(enabled, terrainShading, modelShading, water, shadows, sunStrength, ambientStrength,
				groundTextures, bloom, colorGrading, fxaa, quality, pointLights, pointLightStrength,
				ambientOcclusion, volumetricSunlight, sky, fogColor, groundMist, cloudShadows, rain, 0);
	}

	public HdSettings(boolean enabled, boolean terrainShading, boolean modelShading, boolean water,
			boolean shadows, int sunStrength, int ambientStrength, boolean groundTextures,
			boolean bloom, boolean colorGrading, boolean fxaa, Quality quality,
			PointLights pointLights, int pointLightStrength, int ambientOcclusion, int volumetricSunlight, Sky sky,
			int fogColor, int groundMist, int cloudShadows, int rain, int caustics) {
		this(enabled, terrainShading, modelShading, water, shadows, sunStrength, ambientStrength,
				groundTextures, bloom, colorGrading, fxaa, quality, pointLights, pointLightStrength,
				ambientOcclusion, volumetricSunlight, sky, fogColor, groundMist, cloudShadows, rain, caustics, 0);
	}

	public HdSettings(boolean enabled, boolean terrainShading, boolean modelShading, boolean water,
			boolean shadows, int sunStrength, int ambientStrength, boolean groundTextures,
			boolean bloom, boolean colorGrading, boolean fxaa, Quality quality,
			PointLights pointLights, int pointLightStrength, int ambientOcclusion, int volumetricSunlight, Sky sky,
			int fogColor, int groundMist, int cloudShadows, int rain, int caustics, int lightning) {
		this(enabled, terrainShading, modelShading, water, shadows, sunStrength, ambientStrength,
				groundTextures, bloom, colorGrading, fxaa, quality, pointLights, pointLightStrength,
				ambientOcclusion, volumetricSunlight, sky, fogColor, groundMist, cloudShadows, rain, caustics,
				lightning, false);
	}

	public HdSettings(boolean enabled, boolean terrainShading, boolean modelShading, boolean water,
			boolean shadows, int sunStrength, int ambientStrength, boolean groundTextures,
			boolean bloom, boolean colorGrading, boolean fxaa, Quality quality,
			PointLights pointLights, int pointLightStrength, int ambientOcclusion, int volumetricSunlight, Sky sky,
			int fogColor, int groundMist, int cloudShadows, int rain, int caustics, int lightning,
			boolean waterSpecular) {
		this(enabled, terrainShading, modelShading, water, shadows, sunStrength, ambientStrength,
				groundTextures, bloom, colorGrading, fxaa, quality, pointLights, pointLightStrength,
				ambientOcclusion, volumetricSunlight, sky, fogColor, groundMist, cloudShadows, rain, caustics,
				lightning, waterSpecular, SeasonalTheme.SUMMER, SeasonalHemisphere.NORTHERN);
	}

	public HdSettings(boolean enabled, boolean terrainShading, boolean modelShading, boolean water,
			boolean shadows, int sunStrength, int ambientStrength, boolean groundTextures,
			boolean bloom, boolean colorGrading, boolean fxaa, Quality quality,
			PointLights pointLights, int pointLightStrength, int ambientOcclusion, int volumetricSunlight, Sky sky,
			int fogColor, int groundMist, int cloudShadows, int rain, int caustics, int lightning,
			boolean waterSpecular, SeasonalTheme seasonalTheme, SeasonalHemisphere seasonalHemisphere) {
		this(enabled, terrainShading, modelShading, water, shadows, sunStrength, ambientStrength,
				groundTextures, bloom, colorGrading, fxaa, quality, pointLights, pointLightStrength,
				ambientOcclusion, volumetricSunlight, sky, fogColor, groundMist, cloudShadows, rain, caustics,
				lightning, waterSpecular, seasonalTheme, seasonalHemisphere, 0);
	}

	public HdSettings(boolean enabled, boolean terrainShading, boolean modelShading, boolean water,
			boolean shadows, int sunStrength, int ambientStrength, boolean groundTextures,
			boolean bloom, boolean colorGrading, boolean fxaa, Quality quality,
			PointLights pointLights, int pointLightStrength, int ambientOcclusion, int volumetricSunlight, Sky sky,
			int fogColor, int groundMist, int cloudShadows, int rain, int caustics, int lightning,
			boolean waterSpecular, SeasonalTheme seasonalTheme, SeasonalHemisphere seasonalHemisphere,
			int depthOfField) {
		this(enabled, terrainShading, modelShading, water, shadows, sunStrength, ambientStrength,
				groundTextures, bloom, colorGrading, fxaa, quality, pointLights, pointLightStrength,
				ambientOcclusion, volumetricSunlight, sky, fogColor, groundMist, cloudShadows, rain, caustics,
				lightning, waterSpecular, seasonalTheme, seasonalHemisphere, depthOfField, 100, 100, 100);
	}

	public HdSettings(boolean enabled, boolean terrainShading, boolean modelShading, boolean water,
			boolean shadows, int sunStrength, int ambientStrength, boolean groundTextures,
			boolean bloom, boolean colorGrading, boolean fxaa, Quality quality,
			PointLights pointLights, int pointLightStrength, int ambientOcclusion, int volumetricSunlight, Sky sky,
			int fogColor, int groundMist, int cloudShadows, int rain, int caustics, int lightning,
			boolean waterSpecular, SeasonalTheme seasonalTheme, SeasonalHemisphere seasonalHemisphere,
			int depthOfField, int brightness, int saturation, int contrast) {
		this(enabled, terrainShading, modelShading, water, shadows, sunStrength, ambientStrength,
				groundTextures, bloom, colorGrading, fxaa, quality, pointLights, pointLightStrength,
				ambientOcclusion, volumetricSunlight, sky, fogColor, groundMist, cloudShadows, rain, caustics,
				lightning, waterSpecular, seasonalTheme, seasonalHemisphere, depthOfField, brightness, saturation, contrast, 0);
	}

	public HdSettings(boolean enabled, boolean terrainShading, boolean modelShading, boolean water,
			boolean shadows, int sunStrength, int ambientStrength, boolean groundTextures,
			boolean bloom, boolean colorGrading, boolean fxaa, Quality quality,
			PointLights pointLights, int pointLightStrength, int ambientOcclusion, int volumetricSunlight, Sky sky,
			int fogColor, int groundMist, int cloudShadows, int rain, int caustics, int lightning,
			boolean waterSpecular, SeasonalTheme seasonalTheme, SeasonalHemisphere seasonalHemisphere,
			int depthOfField, int brightness, int saturation, int contrast, int snowfall) {
		this.snowfall = clamp(snowfall, 0, 100);
		this.brightness = clamp(brightness, MIN_BRIGHTNESS, MAX_BRIGHTNESS);
		this.saturation = clamp(saturation, MIN_SATURATION, MAX_SATURATION);
		this.contrast = clamp(contrast, MIN_CONTRAST, MAX_CONTRAST);
		this.waterSpecular = waterSpecular;
		this.seasonalTheme = seasonalTheme == null ? SeasonalTheme.SUMMER : seasonalTheme;
		this.seasonalHemisphere = seasonalHemisphere == null ? SeasonalHemisphere.NORTHERN : seasonalHemisphere;
		this.depthOfField = Math.max(0, Math.min(100, depthOfField));
		this.lightning = Math.max(0, Math.min(100, lightning));
		this.caustics = Math.max(0, Math.min(100, caustics));
		this.rain = Math.max(0, Math.min(100, rain));
		this.cloudShadows = Math.max(0, Math.min(100, cloudShadows));
		this.fogColor = fogColor == NATIVE_FOG ? NATIVE_FOG : fogColor & 0xffffff;
		this.groundMist = Math.max(0, Math.min(100, groundMist));
		this.sky = sky == null ? Sky.NATIVE : sky;
		this.volumetricSunlight = Math.max(0, Math.min(100, volumetricSunlight));
		this.ambientOcclusion = Math.max(0, Math.min(100, ambientOcclusion));
		this.pointLights = pointLights == null ? PointLights.FOLLOW_SHADOWS : pointLights;
		this.pointLightStrength = clampPercent(pointLightStrength);
		this.groundTextures = groundTextures;
		this.bloom = bloom;
		this.colorGrading = colorGrading;
		this.fxaa = fxaa;
		this.quality = quality == null ? Quality.BALANCED : quality;
		this.enabled = enabled;
		this.terrainShading = terrainShading;
		this.modelShading = modelShading;
		this.water = water;
		this.shadows = shadows;
		this.sunStrength = clampPercent(sunStrength);
		this.ambientStrength = clampPercent(ambientStrength);
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}

	public static int clampPercent(int value) {
		if (value < MIN_PERCENT) {
			return MIN_PERCENT;
		}
		if (value > MAX_PERCENT) {
			return MAX_PERCENT;
		}
		return value;
	}

	public boolean isEnabled() {
		return this.enabled;
	}

	public boolean isTerrainShading() {
		return this.terrainShading;
	}

	public boolean postProcessing() {
		return postProcessing(shadows && (terrainShading || modelShading));
	}

	public boolean postProcessing(boolean shadowsAvailable) {
		return enabled && (bloom || colorGrading || fxaa || ambientOcclusion > 0 || depthOfField > 0
				|| colorAdjustmentsActive()
				|| groundMist > 0 || shadowsAvailable && shadows && sunStrength > 0 && volumetricSunlight > 0);
	}

	public boolean colorAdjustmentsActive() {
		return brightness != 100 || saturation != 100 || contrast != 100;
	}

	public boolean isModelShading() {
		return this.modelShading;
	}

	public boolean isWater() {
		return this.water;
	}

	public boolean isShadows() {
		return this.shadows;
	}

	public boolean usePointLights() {
		return pointLightStrength > 0 && (pointLights == PointLights.ON
				|| pointLights == PointLights.FOLLOW_SHADOWS && shadows);
	}

	public int getSunStrength() {
		return this.sunStrength;
	}

	public int getAmbientStrength() {
		return this.ambientStrength;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof HdSettings)) {
			return false;
		}
		HdSettings that = (HdSettings) other;
		return this.enabled == that.enabled
				&& groundTextures == that.groundTextures && bloom == that.bloom
				&& colorGrading == that.colorGrading && fxaa == that.fxaa && quality == that.quality && sky == that.sky
				&& fogColor == that.fogColor && groundMist == that.groundMist && cloudShadows == that.cloudShadows && rain == that.rain && snowfall == that.snowfall
				&& caustics == that.caustics && lightning == that.lightning && waterSpecular == that.waterSpecular
				&& seasonalTheme == that.seasonalTheme && seasonalHemisphere == that.seasonalHemisphere
				&& ambientOcclusion == that.ambientOcclusion && depthOfField == that.depthOfField
				&& brightness == that.brightness && saturation == that.saturation && contrast == that.contrast
				&& volumetricSunlight == that.volumetricSunlight
				&& this.terrainShading == that.terrainShading
				&& this.modelShading == that.modelShading
				&& this.water == that.water
				&& this.shadows == that.shadows
				&& pointLights == that.pointLights && pointLightStrength == that.pointLightStrength
				&& this.sunStrength == that.sunStrength
				&& this.ambientStrength == that.ambientStrength;
	}

	@Override
	public int hashCode() {
		int result = this.enabled ? 1 : 0;
		result = 31 * result + (groundTextures ? 1 : 0);
		result = 31 * result + (bloom ? 1 : 0);
		result = 31 * result + (colorGrading ? 1 : 0);
		result = 31 * result + (fxaa ? 1 : 0);
		result = 31 * result + ambientOcclusion;
		result = 31 * result + depthOfField;
		result = 31 * result + brightness;
		result = 31 * result + saturation;
		result = 31 * result + contrast;
		result = 31 * result + volumetricSunlight;
		result = 31 * result + quality.hashCode();
		result = 31 * result + sky.hashCode();
		result = 31 * result + fogColor;
		result = 31 * result + groundMist;
		result = 31 * result + cloudShadows;
		result = 31 * result + rain;
		result = 31 * result + snowfall;
		result = 31 * result + caustics;
		result = 31 * result + lightning;
		result = 31 * result + (waterSpecular ? 1 : 0);
		result = 31 * result + seasonalTheme.hashCode();
		result = 31 * result + seasonalHemisphere.hashCode();
		result = 31 * result + (this.terrainShading ? 1 : 0);
		result = 31 * result + (this.modelShading ? 1 : 0);
		result = 31 * result + (this.water ? 1 : 0);
		result = 31 * result + (this.shadows ? 1 : 0);
		result = 31 * result + pointLights.hashCode();
		result = 31 * result + pointLightStrength;
		result = 31 * result + this.sunStrength;
		result = 31 * result + this.ambientStrength;
		return result;
	}

	@Override
	public String toString() {
		return "HdSettings{enabled=" + this.enabled
				+ ", caustics=" + caustics + ", lightning=" + lightning + ", waterSpecular=" + waterSpecular
				+ ", seasonalTheme=" + seasonalTheme + ", seasonalHemisphere=" + seasonalHemisphere + ", snowfall=" + snowfall + ", rain=" + rain + ", cloudShadows=" + cloudShadows + ", fogColor=" + fogColor + ", groundMist=" + groundMist + ", sky=" + sky + ", terrain=" + this.terrainShading
				+ ", models=" + this.modelShading
				+ ", water=" + this.water
				+ ", shadows=" + this.shadows + ", pointLights=" + pointLights + ", pointLightStrength=" + pointLightStrength
				+ ", groundTextures=" + groundTextures + ", bloom=" + bloom
				+ ", volumetricSunlight=" + volumetricSunlight + ", ambientOcclusion=" + ambientOcclusion
				+ ", depthOfField=" + depthOfField + ", brightness=" + brightness + ", saturation=" + saturation
				+ ", contrast=" + contrast + ", grading=" + colorGrading + ", fxaa=" + fxaa + ", quality=" + quality
				+ ", sun=" + this.sunStrength
				+ ", ambient=" + this.ambientStrength + "}";
	}
}
