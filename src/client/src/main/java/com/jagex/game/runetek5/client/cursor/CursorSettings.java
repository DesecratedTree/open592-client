package com.jagex.game.runetek5.client.cursor;

import java.io.File;
import java.util.Properties;

import com.jagex.game.runetek5.client.config.PreferenceFile;

/**
 * Whether the client installs the game's cursor set on the canvas.
 *
 * <p>The stock client asks for a custom cursor whenever the pointer hovers
 * something with a cursor type, but the request is gated by a preference byte
 * carried in the server's saved-player-settings packet. When that byte is off
 * — which is the usual state on a private server whose options interface has
 * no custom-cursor toggle — there is no way for the player to turn the cursors
 * back on. This class owns the switch instead: it is on by default, reachable
 * from the dev console ({@code cursor}, {@code cursoron}, {@code cursoroff}),
 * and remembered in a local properties file, so the option survives a restart
 * without depending on the server.
 *
 * <p>The in-game toggle still works: the cs2 opcodes write and read through
 * this class, so the interface and the console always agree.
 */
public final class CursorSettings {

	private static final String FILE_NAME = "cursor.properties";

	private static final String KEY_ENABLED = "customCursor";

	/** The game's own cursors are the better default: they point at what they hover. */
	public static final boolean DEFAULT_ENABLED = true;

	private static boolean enabled = DEFAULT_ENABLED;

	/** Test hook: redirects the properties file (null restores the default). */
	private static File directoryOverride;

	private CursorSettings() {
	}

	public static boolean isEnabled() {
		return enabled;
	}

	public static void setEnabled(boolean value) {
		enabled = value;
	}

	/**
	 * Flips the setting.
	 *
	 * @return the value now in effect
	 */
	public static boolean toggle() {
		enabled = !enabled;
		return enabled;
	}

	/**
	 * Loads the remembered setting. A missing file keeps the default, and so
	 * does an unrecognised value: {@code Boolean.parseBoolean} would quietly
	 * read garbage as {@code false} and turn the cursors off.
	 */
	public static void load() {
		setEnabled(preferences().readBoolean(KEY_ENABLED, enabled));
	}

	/** Persists the setting. Safe to call on every change. */
	public static void save() {
		Properties properties = new Properties();
		properties.setProperty(KEY_ENABLED, Boolean.toString(enabled));
		preferences().write(properties);
	}

	public static void reset() {
		enabled = DEFAULT_ENABLED;
	}

	/** Test hook: redirects the properties file under the given directory. */
	static void setDirectoryForTest(File directory) {
		directoryOverride = directory;
	}

	/** Test hook: sets the flag without touching the file. */
	static void setForTest(boolean value) {
		enabled = value;
	}

	private static PreferenceFile preferences() {
		return new PreferenceFile(FILE_NAME, "open592 custom cursors", directoryOverride);
	}
}
