package com.jagex.game.runetek5.client.cursor;

import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.deob.Class126;

/** Console and interface changes share the same local preference. */
public final class CursorFeature {
	private CursorFeature() {
	}

	public static String executeCommand(String command) {
		boolean enabled;
		if (command.equalsIgnoreCase("cursor")) {
			enabled = !CursorSettings.isEnabled();
		} else if (command.equalsIgnoreCase("cursoron")) {
			enabled = true;
		} else if (command.equalsIgnoreCase("cursoroff")) {
			enabled = false;
		} else {
			return null;
		}
		setAndSave(enabled);
		return enabled ? "custom cursors enabled" : "custom cursors disabled";
	}

	/** Opcode 6028 also writes the legacy preferences record in its original order. */
	public static void setFromScript(boolean enabled) {
		TextureOpBrightness.aClass50_Sub1_1.aBoolean304 = enabled;
		setAndSave(enabled);
		TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
	}

	private static void setAndSave(boolean enabled) {
		CursorSettings.setEnabled(enabled);
		CursorSettings.save();
	}
}
