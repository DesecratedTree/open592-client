package com.jagex.game.runetek5.client.features;

import com.jagex.game.runetek5.client.cursor.CursorFeature;
import java.util.function.Function;

import com.jagex.game.runetek5.client.animation.Tweening;
import com.jagex.game.runetek5.client.camera.CameraPreferences;
import com.jagex.game.runetek5.client.cursor.CursorSettings;
import com.jagex.game.runetek5.client.cycle.FramePacer;
import com.jagex.game.runetek5.client.cycle.FrameRateStats;

/** Built-in feature lifecycle. Renderer preferences load separately at toolkit setup. */
public final class ClientFeatures {

	/** Declaration order controls command precedence and preference I/O. */
	private enum BuiltIn {
		FPS_OVERLAY(FeatureCommands::overlay),
		CAMERA(CameraPreferences::load, CameraPreferences::save, command -> null),
		CURSOR(CursorSettings::load, CursorSettings::save, CursorFeature::executeCommand),
		TWEENING(Tweening::load, Tweening::save, FeatureCommands::tween),
		FRAME_LIMIT(FeatureCommands::frameLimit);

		final Runnable load;
		final Runnable save;
		final Function<String, String> command;

		// Session-only commands have no preferences.
		BuiltIn(Function<String, String> command) {
			this(() -> {}, () -> {}, command);
		}

		BuiltIn(Runnable load, Runnable save, Function<String, String> command) {
			this.load = load;
			this.save = save;
			this.command = command;
		}
	}

	private ClientFeatures() {
	}

	/** A null response leaves the command for the next console handler. */
	public static String executeCommand(String command) {
		for (BuiltIn feature : BuiltIn.values()) {
			String response = feature.command.apply(command);
			if (response != null) {
				return response;
			}
		}
		return null;
	}

	public static void loadPreferences() {
		for (BuiltIn feature : BuiltIn.values()) {
			feature.load.run();
		}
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
		for (BuiltIn feature : BuiltIn.values()) {
			feature.save.run();
		}
	}
}
