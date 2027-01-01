package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.client.camera.CameraZoom;

/** Pure depth-of-field parameters shared by the post resolve and its checks. */
final class HdDepthOfField {
	static final int MAX_SAMPLES = 12;
	private static final float BLUR_SCALE = 0.0045F;
	private static final float MIN_BLUR = 2F;
	private static final float MIN_VISIBLE_BLUR = 0.5F;
	private static final float MAX_BLUR = 8F;
	private static final float FOCUS_OFFSET = 700F;
	private static final float MIN_RANGE = 512F;
	private static final float RANGE_SCALE = 0.65F;

	private HdDepthOfField() {
	}

	static int samples(HdSettings.Quality quality) {
		switch (quality) {
			case PERFORMANCE: return 5;
			case HIGH: return 12;
			default: return 8;
		}
	}

	static float maxBlurPixels(int height, int percent) {
		int amount = Math.max(0, Math.min(100, percent));
		if (amount == 0) return 0F;
		float limit = Math.max(MIN_BLUR, Math.min(MAX_BLUR, height * BLUR_SCALE));
		return Math.max(MIN_VISIBLE_BLUR, limit * amount / 100F);
	}

	// Match the camera distance used by CameraZoom, then keep the player in focus.
	static float focusDistance(int pitch) {
		return CameraZoom.computeDistance(pitch) + FOCUS_OFFSET;
	}

	static float range(float focus) {
		return Math.max(MIN_RANGE, focus * RANGE_SCALE);
	}

	static boolean active(HdSettings settings, boolean hasDepth) {
		return hasDepth && settings != null && settings.isEnabled() && settings.depthOfField > 0;
	}
}
