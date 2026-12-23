package com.jagex.game.runetek5.client.features;

import com.jagex.game.runetek5.client.animation.Tweening;
import com.jagex.game.runetek5.client.camera.CameraPreferences;
import com.jagex.game.runetek5.client.cursor.CursorSettings;

/** Startup hooks for built-in features. Renderer preferences load separately at toolkit setup. */
public final class ClientFeatures {

	private ClientFeatures() {
	}

	public static void loadPreferences() {
		CameraPreferences.load();
		CursorSettings.load();
		Tweening.load();
	}
}
