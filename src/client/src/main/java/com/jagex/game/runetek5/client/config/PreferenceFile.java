package com.jagex.game.runetek5.client.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/** Best-effort storage for one local feature. Each feature owns its keys and defaults. */
public final class PreferenceFile {

	private final String name;
	private final String description;
	private final File directory;

	public PreferenceFile(String name, String description, File directory) {
		this.name = name;
		this.description = description;
		this.directory = directory;
	}

	private File file() {
		File base = directory == null ? new File(System.getProperty("user.home"), ".open592") : directory;
		return new File(base, name);
	}

	public Properties read() {
		try (FileInputStream input = new FileInputStream(file())) {
			Properties properties = new Properties();
			properties.load(input);
			return properties;
		} catch (IOException | SecurityException | IllegalArgumentException ignored) {
			// Malformed Unicode escapes can leave a partially populated map. Discard it.
			return new Properties();
		}
	}

	public boolean readBoolean(String key, boolean fallback) {
		String value = read().getProperty(key, "").trim();
		if ("true".equalsIgnoreCase(value)) {
			return true;
		}
		if ("false".equalsIgnoreCase(value)) {
			return false;
		}
		return fallback;
	}

	public void write(Properties properties) {
		try {
			File target = file();
			File parent = target.getParentFile();
			if (parent != null) {
				parent.mkdirs();
			}
			try (FileOutputStream output = new FileOutputStream(target)) {
				properties.store(output, description);
			}
		} catch (IOException | SecurityException ignored) {
			// The in-memory setting still applies when storage is unavailable.
		}
	}
}
