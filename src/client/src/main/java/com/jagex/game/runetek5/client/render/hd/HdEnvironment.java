package com.jagex.game.runetek5.client.render.hd;

/**
 * Pure selection of the 117 HD lighting environment for the current 592 scene.
 *
 * <p>592 already chooses the per-region and per-plane sun direction, brightness
 * and fog colour through {@code GlToolkit}. This class adapts those native
 * values instead of inventing a second environment table: it keeps the scene's
 * sun direction, scales sunlight and ambient fill by the plane and underwater
 * state, and leaves fog to the native {@code gl_Fog} state so the existing
 * {@code FogDistance} scaling is applied exactly once.</p>
 */
public final class HdEnvironment {

	/** Environment kind selected from the native scene state. */
	public enum Kind {
		OUTDOOR,
		INTERIOR,
		UNDERWATER
	}

	/** Used only when the native scene gives no usable sun direction. */
	private static final float DEFAULT_SUN_X = 0.4581F;
	private static final float DEFAULT_SUN_Y = 0.8144F;
	private static final float DEFAULT_SUN_Z = 0.3563F;

	/** Sun brightness at or below this means an interior environment. */
	public static final float INTERIOR_BRIGHTNESS = 0.05F;

	public static final float UNDERWATER_SUN_SCALE = 0.35F;
	public static final float UNDERWATER_AMBIENT_SCALE = 0.90F;
	public static final float INTERIOR_SUN_SCALE = 0.25F;
	public static final float INTERIOR_AMBIENT_SCALE = 1.15F;

	public static final HdEnvironment DEFAULT = new HdEnvironment(Kind.OUTDOOR, 0, 0, 0,
		DEFAULT_SUN_X, DEFAULT_SUN_Y, DEFAULT_SUN_Z, 1.0F, 1.0F, 1.0F);

	private final HdSkyLighting lighting;
	private final HdSeasonTheme season;
	private final Kind kind;

	private final int regionX;

	private final int regionY;

	private final int plane;

	private final float sunX;

	private final float sunY;

	private final float sunZ;

	private final float sunScale;

	private final float ambientScale;

	private final float planeScale;

	private HdEnvironment(Kind kind, int regionX, int regionY, int plane, float sunX, float sunY,
			float sunZ, float sunScale, float ambientScale, float planeScale) {
		this(kind, regionX, regionY, plane, sunX, sunY, sunZ, sunScale, ambientScale, planeScale,
				null, HdSeasonTheme.NONE);
	}

	private HdEnvironment(Kind kind, int regionX, int regionY, int plane, float sunX, float sunY,
			float sunZ, float sunScale, float ambientScale, float planeScale, HdSkyLighting lighting,
			HdSeasonTheme season) {
		this.lighting = lighting;
		this.season = season == null ? HdSeasonTheme.NONE : season;
		this.kind = kind;
		this.regionX = regionX;
		this.regionY = regionY;
		this.plane = plane;
		this.sunX = sunX;
		this.sunY = sunY;
		this.sunZ = sunZ;
		this.sunScale = sunScale;
		this.ambientScale = ambientScale;
		this.planeScale = planeScale;
	}

	/**
	 * Selects an environment from the native scene state. Downward native sun
	 * vectors are flipped upward so surface lighting uses the sky side.
	 *
	 * @param regionX native scene base X in world tiles
	 * @param regionY native scene base Y in world tiles
	 * @param plane current scene plane (0 is the ground plane)
	 * @param underwater true while the native underwater view is active
	 * @param sunBrightness native scene sun brightness (0..1 expected, clamped)
	 * @param sunDirection native scene sun direction, may be null or zero
	 */
	public static HdEnvironment select(int regionX, int regionY, int plane, boolean underwater,
			float sunBrightness, float[] sunDirection) {
		float brightness = clamp01(sunBrightness);
		float dirX = DEFAULT_SUN_X;
		float dirY = DEFAULT_SUN_Y;
		float dirZ = DEFAULT_SUN_Z;
		boolean directionValid = false;
		if (sunDirection != null && sunDirection.length >= 3) {
			float x = sunDirection[0];
			float y = sunDirection[1];
			float z = sunDirection[2];
			if (isFinite(x) && isFinite(y) && isFinite(z)) {
				float length = (float) Math.sqrt(x * x + y * y + z * z);
				if (length > 0.0001F) {
					dirX = x / length;
					dirY = y / length;
					dirZ = z / length;
					// 592 passes the sun vector with the scene sign convention
					// (water effects negate it), so point downward vectors up
					// before using them as a surface light direction.
					if (dirY < 0.0F) {
						dirX = -dirX;
						dirY = -dirY;
						dirZ = -dirZ;
					}
					directionValid = true;
				}
			}
		}
		Kind kind;
		float sun;
		float ambient;
		if (underwater) {
			kind = Kind.UNDERWATER;
			sun = brightness * UNDERWATER_SUN_SCALE;
			ambient = UNDERWATER_AMBIENT_SCALE;
		} else if (!directionValid || brightness <= INTERIOR_BRIGHTNESS) {
			kind = Kind.INTERIOR;
			sun = brightness * INTERIOR_SUN_SCALE;
			ambient = INTERIOR_AMBIENT_SCALE;
		} else {
			kind = Kind.OUTDOOR;
			sun = brightness;
			ambient = 1.0F;
		}
		float planeScale = planeScale(plane);
		return new HdEnvironment(kind, regionX, regionY, plane, dirX, dirY, dirZ, sun, ambient,
			planeScale);
	}

	/** Upper planes darker than the ground plane in the native scene depth. */
	public static float planeScale(int plane) {
		if (plane <= 0) {
			return 1.0F;
		}
		if (plane == 1) {
			return 0.92F;
		}
		return 0.85F;
	}

	private static float clamp01(float value) {
		if (!isFinite(value) || value <= 0.0F) {
			return 0.0F;
		}
		return value > 1.0F ? 1.0F : value;
	}

	private static boolean isFinite(float value) {
		return !Float.isNaN(value) && !Float.isInfinite(value);
	}

	HdEnvironment withLighting(HdSkyLighting light) {
		if (light == null || kind != Kind.OUTDOOR) return this;
		return new HdEnvironment(kind, regionX, regionY, plane, light.x, light.y, light.z,
				sunScale, ambientScale, planeScale, light, season);
	}

	HdEnvironment withSeason(HdSeasonTheme value) {
		HdSeasonTheme selected = value == null ? HdSeasonTheme.NONE : value;
		if (kind != Kind.OUTDOOR || selected == season) return this;
		return new HdEnvironment(kind, regionX, regionY, plane, sunX, sunY, sunZ,
				sunScale, ambientScale, planeScale, lighting, selected);
	}

	public Kind getKind() {
		return this.kind;
	}

	public int getRegionX() {
		return this.regionX;
	}

	public int getRegionY() {
		return this.regionY;
	}

	public int getPlane() {
		return this.plane;
	}

	public float getSunX() {
		return this.sunX;
	}

	public float getSunY() {
		return this.sunY;
	}

	public float getSunZ() {
		return this.sunZ;
	}

	/** Effective sunlight multiplier: environment scale times plane scale. */
	public float getEffectiveSunScale() {
		return this.sunScale * this.planeScale * this.season.sunScale;
	}

	/** Effective ambient multiplier: environment scale times plane scale. */
	public float getEffectiveAmbientScale() {
		return this.ambientScale * this.planeScale * this.season.ambientScale;
	}

	public float getSunTintR() {
		float tint = lighting != null ? lighting.red : this.kind == Kind.UNDERWATER ? 0.55F : 1.00F;
		return tint * season.sunR;
	}

	public float getSunTintG() {
		float tint = lighting != null ? lighting.green : this.kind == Kind.UNDERWATER ? 0.85F : 0.95F;
		return tint * season.sunG;
	}

	public float getSunTintB() {
		float tint = lighting != null ? lighting.blue : this.kind == Kind.UNDERWATER ? 1.00F : 0.85F;
		return tint * season.sunB;
	}

	public float getAmbientTintR() {
		float tint = lighting != null ? lighting.ambientR : this.kind == Kind.UNDERWATER ? 0.75F
				: this.kind == Kind.INTERIOR ? 1.05F : 1.00F;
		return tint * season.ambientR;
	}

	public float getAmbientTintG() {
		float tint = lighting != null ? lighting.ambientG : this.kind == Kind.UNDERWATER ? 0.95F
				: this.kind == Kind.INTERIOR ? 1.00F : 1.02F;
		return tint * season.ambientG;
	}

	public float getAmbientTintB() {
		float tint = lighting != null ? lighting.ambientB : this.kind == Kind.UNDERWATER ? 1.15F
				: this.kind == Kind.INTERIOR ? 0.92F : 1.08F;
		return tint * season.ambientB;
	}

	public String describe() {
		return "kind=" + this.kind + " region=" + this.regionX + "," + this.regionY
				+ " plane=" + this.plane + " sun=" + round(this.sunX) + "," + round(this.sunY) + ","
				+ round(this.sunZ) + " sunScale=" + round(getEffectiveSunScale())
				+ " ambientScale=" + round(getEffectiveAmbientScale())
				+ (season.isNone() ? "" : " season=" + season.resolved);
	}

	private static float round(float value) {
		return Math.round(value * 1000.0F) / 1000.0F;
	}
}
