package com.jagex.game.runetek5.client.render.hd;

/**
 * Fixed, deterministic terrain/model/point-light fixture for 117 HD verification.
 *
 * <p>The fixture draws two quads through the active terrain and model programs
 * into an offscreen target: one with no point lights and one with a single
 * fixed warm point light. The resulting pixels are compared with pure helpers
 * so point-light pixel changes can be checked without a live game session.</p>
 */
public final class HdFixture {

	public static final int WIDTH = 64;

	public static final int HEIGHT = 64;

	public static final HdSettings SETTINGS_LIGHTS_OFF = new HdSettings(true, true, true, false, false, 100, 100);

	public static final HdSettings SETTINGS_LIGHTS_ON = new HdSettings(true, true, true, false, true, 100, 100);

	public static final HdEnvironment ENVIRONMENT = HdEnvironment.DEFAULT;

	/** Fixed world-space light near the upper-right of the quad; quad sits at z = -2. */
	public static final float LIGHT_X = 0.5F;

	public static final float LIGHT_Y = 0.5F;

	public static final float LIGHT_Z = -1.0F;

	public static final float LIGHT_RADIUS = 1.6F;

	public static final float LIGHT_R = 0.9F;

	public static final float LIGHT_G = 0.55F;

	public static final float LIGHT_B = 0.3F;

	/** Near-light sample region in GL coordinates (y up), away from quad edges. */
	public static final int NEAR_X0 = 39;
	public static final int NEAR_Y0 = 39;
	public static final int NEAR_X1 = 61;
	public static final int NEAR_Y1 = 61;

	/** Far-from-light sample region in GL coordinates (y up). */
	public static final int FAR_X0 = 2;
	public static final int FAR_Y0 = 2;
	public static final int FAR_X1 = 14;
	public static final int FAR_Y1 = 14;

	public static final int MIN_NEAR_BRIGHTNESS_DELTA = 40;

	public static final int MIN_SHADOW_DARK_PIXELS = 20;

	public static final int MIN_SHADOW_DARKENING = 10;

	/** Fixed caster quad whose shadow lands over the central receiver quad. */
	public static final float[][] SHADOW_CASTER_QUAD = new float[][] {
		{0.885F, 1.885F, -1.0F},
		{2.085F, 1.885F, -1.0F},
		{2.085F, 3.085F, -1.0F},
		{0.885F, 3.085F, -1.0F}
	};

	/** RGBA pixels read back for the fixture passes; rows are bottom-up. */
	public static final class Result {

		public final byte[] terrainUnlit;

		public final byte[] terrainLit;

		public final byte[] modelUnlit;

		public final byte[] modelLit;

		public final byte[] terrainShadowed;

		public final byte[] modelShadowed;

		public final boolean shadows;

		Result(byte[] terrainUnlit, byte[] terrainLit, byte[] modelUnlit, byte[] modelLit,
				byte[] terrainShadowed, byte[] modelShadowed, boolean shadows) {
			this.terrainUnlit = terrainUnlit;
			this.terrainLit = terrainLit;
			this.modelUnlit = modelUnlit;
			this.modelLit = modelLit;
			this.terrainShadowed = terrainShadowed;
			this.modelShadowed = modelShadowed;
			this.shadows = shadows;
		}
	}

	/** Measured darkening between an unshadowed and shadowed fixture pass. */
	public static final class ShadowMetrics {

		public final int darkerPixels;

		public final int brighterPixels;

		public final int maxDarkening;

		ShadowMetrics(int darkerPixels, int brighterPixels, int maxDarkening) {
			this.darkerPixels = darkerPixels;
			this.brighterPixels = brighterPixels;
			this.maxDarkening = maxDarkening;
		}

		@Override
		public String toString() {
			return "darkerPixels=" + this.darkerPixels + " brighterPixels=" + this.brighterPixels
					+ " maxDarkening=" + this.maxDarkening;
		}
	}

	/** Measured pixel changes between the unlit and lit fixture passes. */
	public static final class Metrics {

		public final int changedPixels;

		public final int nearBrightnessDelta;

		public final int farBrightnessDelta;

		public final int nearRedDelta;

		public final int nearBlueDelta;

		Metrics(int changedPixels, int nearBrightnessDelta, int farBrightnessDelta,
				int nearRedDelta, int nearBlueDelta) {
			this.changedPixels = changedPixels;
			this.nearBrightnessDelta = nearBrightnessDelta;
			this.farBrightnessDelta = farBrightnessDelta;
			this.nearRedDelta = nearRedDelta;
			this.nearBlueDelta = nearBlueDelta;
		}

		@Override
		public String toString() {
			return "changedPixels=" + this.changedPixels
					+ " nearBrightnessDelta=" + this.nearBrightnessDelta
					+ " farBrightnessDelta=" + this.farBrightnessDelta
					+ " nearRedDelta=" + this.nearRedDelta
					+ " nearBlueDelta=" + this.nearBlueDelta;
		}
	}

	private HdFixture() {
	}

	/** Fixed shadow view used by the fixture's directional shadow pass. */
	public static HdShadowMap.ShadowView shadowView() {
		return HdShadowMap.select(new float[] {ENVIRONMENT.getSunX(), ENVIRONMENT.getSunY(),
				ENVIRONMENT.getSunZ()}, 0.0F, 0.0F, -2.0F, 4.0F, 4.0F, 16.0F);
	}

	/** The single fixed point light, built through the normal snapshot selector. */
	public static HdPointLights lights() {
		float[] raw = new float[] {LIGHT_X, LIGHT_Y, LIGHT_Z, LIGHT_R, LIGHT_G, LIGHT_B, LIGHT_RADIUS};
		return HdPointLights.select(raw, 1, 1);
	}

	/**
	 * Measures and checks the point-light pass against the unlit pass. The
	 * region near the fixed light must brighten clearly and stay warm, while
	 * the far region must change much less.
	 */
	public static Metrics verifyPointLight(String label, byte[] unlit, byte[] lit) {
		Metrics metrics = measure(unlit, lit);
		if (metrics.changedPixels == 0) {
			throw new AssertionError("117 HD fixture " + label + " changed no pixels: " + metrics);
		}
		if (metrics.nearBrightnessDelta < MIN_NEAR_BRIGHTNESS_DELTA) {
			throw new AssertionError("117 HD fixture " + label + " did not brighten near the light: "
					+ metrics);
		}
		if (metrics.farBrightnessDelta < 0
				|| metrics.farBrightnessDelta * 3 >= metrics.nearBrightnessDelta) {
			throw new AssertionError("117 HD fixture " + label
					+ " lit the far region too strongly: " + metrics);
		}
		if (metrics.nearRedDelta <= metrics.nearBlueDelta) {
			throw new AssertionError("117 HD fixture " + label
					+ " did not shift toward the warm light colour: " + metrics);
		}
		return metrics;
	}

	/** Counts pixel and region brightness changes between two RGBA buffers. */
	public static Metrics measure(byte[] unlit, byte[] lit) {
		checkSize(unlit, "unlit");
		checkSize(lit, "lit");
		int changed = 0;
		long nearUnlit = 0L;
		long nearLit = 0L;
		long farUnlit = 0L;
		long farLit = 0L;
		long nearRedUnlit = 0L;
		long nearRedLit = 0L;
		long nearBlueUnlit = 0L;
		long nearBlueLit = 0L;
		int nearCount = 0;
		int farCount = 0;
		for (int y = 0; y < HEIGHT; y++) {
			for (int x = 0; x < WIDTH; x++) {
				int offset = (y * WIDTH + x) * 4;
				int ur = unlit[offset] & 0xFF;
				int ug = unlit[offset + 1] & 0xFF;
				int ub = unlit[offset + 2] & 0xFF;
				int lr = lit[offset] & 0xFF;
				int lg = lit[offset + 1] & 0xFF;
				int lb = lit[offset + 2] & 0xFF;
				if (ur != lr || ug != lg || ub != lb) {
					changed++;
				}
				if (x >= NEAR_X0 && x < NEAR_X1 && y >= NEAR_Y0 && y < NEAR_Y1) {
					nearUnlit += ur + ug + ub;
					nearLit += lr + lg + lb;
					nearRedUnlit += ur;
					nearRedLit += lr;
					nearBlueUnlit += ub;
					nearBlueLit += lb;
					nearCount++;
				} else if (x >= FAR_X0 && x < FAR_X1 && y >= FAR_Y0 && y < FAR_Y1) {
					farUnlit += ur + ug + ub;
					farLit += lr + lg + lb;
					farCount++;
				}
			}
		}
		if (nearCount == 0 || farCount == 0) {
			throw new AssertionError("117 HD fixture sample regions are empty");
		}
		return new Metrics(changed,
				(int) ((nearLit - nearUnlit) / nearCount),
				(int) ((farLit - farUnlit) / farCount),
				(int) ((nearRedLit - nearRedUnlit) / nearCount),
				(int) ((nearBlueLit - nearBlueUnlit) / nearCount));
	}

	/**
	 * Checks that a shadowed pass darkens pixels relative to the unshadowed pass
	 * without making any pixel brighter.
	 */
	public static ShadowMetrics verifyShadowEffect(String label, byte[] unshadowed, byte[] shadowed) {
		checkSize(unshadowed, label + " unshadowed");
		checkSize(shadowed, label + " shadowed");
		int darker = 0;
		int brighter = 0;
		int maxDarkening = 0;
		for (int offset = 0; offset < unshadowed.length; offset += 4) {
			int before = (unshadowed[offset] & 0xFF) + (unshadowed[offset + 1] & 0xFF)
					+ (unshadowed[offset + 2] & 0xFF);
			int after = (shadowed[offset] & 0xFF) + (shadowed[offset + 1] & 0xFF)
					+ (shadowed[offset + 2] & 0xFF);
			int delta = before - after;
			if (delta > 1) {
				darker++;
				if (delta > maxDarkening) {
					maxDarkening = delta;
				}
			} else if (delta < -1) {
				brighter++;
			}
		}
		ShadowMetrics metrics = new ShadowMetrics(darker, brighter, maxDarkening);
		if (metrics.brighterPixels != 0) {
			throw new AssertionError("117 HD fixture " + label
					+ " shadow pass brightened pixels: " + metrics);
		}
		if (metrics.darkerPixels < MIN_SHADOW_DARK_PIXELS
				|| metrics.maxDarkening < MIN_SHADOW_DARKENING) {
			throw new AssertionError("117 HD fixture " + label
					+ " shadow pass did not darken enough: " + metrics);
		}
		return metrics;
	}

	/** Fails when two fixture runs differ in any byte, checking frame determinism. */
	public static void verifyDeterministic(Result first, Result second) {
		if (first == null || second == null) {
			throw new AssertionError("117 HD fixture was not rendered twice");
		}
		compare("terrainUnlit", first.terrainUnlit, second.terrainUnlit);
		compare("terrainLit", first.terrainLit, second.terrainLit);
		compare("modelUnlit", first.modelUnlit, second.modelUnlit);
		compare("modelLit", first.modelLit, second.modelLit);
		compare("terrainShadowed", first.terrainShadowed, second.terrainShadowed);
		compare("modelShadowed", first.modelShadowed, second.modelShadowed);
	}

	private static void compare(String label, byte[] first, byte[] second) {
		checkSize(first, label + " first");
		checkSize(second, label + " second");
		if (!java.util.Arrays.equals(first, second)) {
			throw new AssertionError("117 HD fixture " + label + " was not deterministic");
		}
	}

	private static void checkSize(byte[] pixels, String label) {
		if (pixels == null || pixels.length != WIDTH * HEIGHT * 4) {
			throw new AssertionError("117 HD fixture " + label + " pixel buffer has the wrong size");
		}
	}
}
