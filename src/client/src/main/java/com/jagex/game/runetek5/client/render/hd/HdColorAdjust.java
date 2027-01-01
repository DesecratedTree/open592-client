package com.jagex.game.runetek5.client.render.hd;

/** Pure brightness, saturation and contrast parameters for the post resolve. */
final class HdColorAdjust {
	static final int MIN_BRIGHTNESS = HdSettings.MIN_BRIGHTNESS;
	static final int MAX_BRIGHTNESS = HdSettings.MAX_BRIGHTNESS;
	static final int MIN_SATURATION = HdSettings.MIN_SATURATION;
	static final int MAX_SATURATION = HdSettings.MAX_SATURATION;
	static final int MIN_CONTRAST = HdSettings.MIN_CONTRAST;
	static final int MAX_CONTRAST = HdSettings.MAX_CONTRAST;
	static final int NEUTRAL = 100;

	private HdColorAdjust() {
	}

	static int clampBrightness(int percent) {
		return Math.max(MIN_BRIGHTNESS, Math.min(MAX_BRIGHTNESS, percent));
	}

	static int clampSaturation(int percent) {
		return Math.max(MIN_SATURATION, Math.min(MAX_SATURATION, percent));
	}

	static int clampContrast(int percent) {
		return Math.max(MIN_CONTRAST, Math.min(MAX_CONTRAST, percent));
	}

	static float saturation(int percent) {
		return clampSaturation(percent) / 100F;
	}

	static float contrast(int percent) {
		return clampContrast(percent) / 100F;
	}

	/** Upstream brightness maps to gamma correction as 100 / brightness. */
	static float gamma(int percent) {
		return NEUTRAL / (float) clampBrightness(percent);
	}

	static boolean active(HdSettings settings) {
		return settings != null && settings.isEnabled() && settings.colorAdjustmentsActive();
	}
}
