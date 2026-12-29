package com.jagex.game.runetek5.client.animation;

import java.io.File;
import java.util.Properties;

import com.jagex.game.runetek5.client.config.PreferenceFile;

import com.jagex.game.runetek5.deob.OutputStream_Sub1;

/**
 * Whether animations interpolate between keyframes.
 *
 * <p>The renderers ask {@code OutputStream_Sub1.aBoolean244} on every animation
 * lookup, and stock only sets that flag from the dev console's {@code tween}
 * command, so a fresh client plays every sequence frame-by-frame until someone
 * types it. This class owns the value instead: tweening is off by default so
 * stock behavior is unchanged. RuneLite's Animation Smoothing plugin enables
 * per-animation smoothing through {@link AnimationSmoothing}; the console still
 * toggles the global force here so its messages and the flag cannot drift, and
 * the choice is remembered in a local properties file.
 *
 * <p>Sequences that already ask to tween are unaffected — this only forces the
 * ones that would otherwise step.
 */
public final class Tweening {

	private static final String FILE_NAME = "tween.properties";

	private static final String KEY_ENABLED = "tweening";

	/** Off by default: stock behavior. The RuneLite Animation Smoothing plugin opts in. */
	public static final boolean DEFAULT_ENABLED = false;

	private static boolean enabled = DEFAULT_ENABLED;

	/** Test hook: redirects the properties file (null restores the default). */
	private static File directoryOverride;

	private Tweening() {
	}

	public static boolean isEnabled() {
		return enabled;
	}

	/** Sets the flag and pushes it to the renderers' shared field. */
	public static void setEnabled(boolean value) {
		enabled = value;
		OutputStream_Sub1.aBoolean244 = value;
	}

	/**
	 * Flips the flag.
	 *
	 * @return the value now in effect
	 */
	public static boolean toggle() {
		setEnabled(!enabled);
		return enabled;
	}

	/**
	 * Loads the remembered choice and pushes it to the renderers. A missing
	 * file keeps the default, and so does an unrecognised value:
	 * {@code Boolean.parseBoolean} would quietly read garbage as {@code false}
	 * and switch tweening off.
	 */
	public static void load() {
		setEnabled(preferences().readBoolean(KEY_ENABLED, enabled));
	}

	/** Persists the choice. Safe to call on every change. */
	public static void save() {
		Properties properties = new Properties();
		properties.setProperty(KEY_ENABLED, Boolean.toString(enabled));
		preferences().write(properties);
	}

	/** Restores the shipped default and pushes it. */
	public static void reset() {
		setEnabled(DEFAULT_ENABLED);
	}

	/** Test hook: redirects the properties file under the given directory. */
	static void setDirectoryForTest(File directory) {
		directoryOverride = directory;
	}

	/** Test hook: sets the flag without touching the file. */
	static void setForTest(boolean value) {
		setEnabled(value);
	}

	private static PreferenceFile preferences() {
		return new PreferenceFile(FILE_NAME, "open592 animation tweening", directoryOverride);
	}
}
