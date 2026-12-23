package com.jagex.game.runetek5.client.features;

import com.jagex.game.runetek5.client.animation.Tweening;
import com.jagex.game.runetek5.client.cursor.CursorSettings;
import com.jagex.game.runetek5.client.cycle.FrameRateLimit;
import com.jagex.game.runetek5.config.particle.ParticleProducerType;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatch;

/** Local feature commands called after the client checks console access. */
public final class FeatureCommands {

	private FeatureCommands() {
	}

	/** Returns a console message, or null to continue through the original dispatcher. */
	public static String execute(String command) {
		if (command.equalsIgnoreCase("fpson")) {
			return setFpsVisible(true);
		}
		if (command.equalsIgnoreCase("fpsoff")) {
			return setFpsVisible(false);
		}
		if (command.equalsIgnoreCase("displayfps")) {
			return setFpsVisible(!MusicPatch.aBoolean507);
		}
		if (command.equalsIgnoreCase("cursor")) {
			return setCursor(!CursorSettings.isEnabled());
		}
		if (command.equalsIgnoreCase("cursoron")) {
			return setCursor(true);
		}
		if (command.equalsIgnoreCase("cursoroff")) {
			return setCursor(false);
		}
		if (command.equalsIgnoreCase("tween")) {
			boolean enabled = Tweening.toggle();
			Tweening.save();
			return enabled ? "Forced tweening ENABLED!" : "Forced tweening disabled.";
		}
		if (command.startsWith("maxfps")) {
			if (command.length() > 6) {
				FrameRateLimit.setConfiguredFps(ParticleProducerType.method3113(command.substring(6).trim()));
			}
			return "maxfps=" + FrameRateLimit.getConfiguredFps() + " (0 = uncapped)";
		}
		return null;
	}

	private static String setFpsVisible(boolean visible) {
		MusicPatch.aBoolean507 = visible;
		return visible ? "fps debug enabled" : "fps debug disabled";
	}

	private static String setCursor(boolean enabled) {
		CursorSettings.setEnabled(enabled);
		CursorSettings.save();
		return enabled ? "custom cursors enabled" : "custom cursors disabled";
	}
}
