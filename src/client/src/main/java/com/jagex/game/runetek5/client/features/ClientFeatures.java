package com.jagex.game.runetek5.client.features;

import com.jagex.game.runetek5.client.animation.Tweening;
import com.jagex.game.runetek5.client.camera.CameraPreferences;
import com.jagex.game.runetek5.client.cursor.CursorSettings;
import com.jagex.game.runetek5.client.cycle.FramePacer;
import com.jagex.game.runetek5.client.cycle.FrameRateStats;

/** Built-in feature lifecycle. Renderer preferences load separately at toolkit setup. */
public final class ClientFeatures {

	private ClientFeatures() {
	}

	public static void loadPreferences() {
		CameraPreferences.load();
		CursorSettings.load();
		Tweening.load();
	}

	/** AWT callbacks request resets. Only the loop may change clock state. */
	public static void onStart(FramePacer pacer) {
		pacer.requestReset();
		FrameRateStats.requestReset();
	}

	public static void onFocusGained(FramePacer pacer) {
		pacer.requestReset();
	}

	public static void savePreferences() {
		CameraPreferences.save();
		CursorSettings.save();
		Tweening.save();
	}
}
