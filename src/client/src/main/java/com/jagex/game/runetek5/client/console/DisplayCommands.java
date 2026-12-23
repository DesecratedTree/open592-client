package com.jagex.game.runetek5.client.console;

import com.jagex.game.runetek5.ParticleList;
import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.deob.Class120;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class269;
import com.jagex.game.runetek5.deob.RuntimeException_Sub1;
import com.jagex.game.runetek5.deob.Static441;

final class DisplayCommands {

	private DisplayCommands() {
	}

	static int displayMode(String command, String prefix, int minimum) {
		if (command.length() != 3 || !command.regionMatches(true, 0, prefix, 0, 2)) {
			return -1;
		}
		int mode = command.charAt(2) - '0';
		return mode >= minimum && mode <= 3 ? mode : -1;
	}

	static boolean execute(String command) {
		int window = displayMode(command, "wm", 1);
		if (window != -1) {
			Class120.method4107(window, window == 3 ? 768 : -1, window == 3 ? 1024 : -1, false);
			Static441.method5568("wm" + window + (Class269.method5664() == window ? " succeeded" : " failed"));
			return true;
		}
		int toolkit = displayMode(command, "tk", 0);
		if (toolkit == -1) {
			return false;
		}
		ParticleList.method3551(toolkit);
		if (Packet.anInt2973 != toolkit) {
			Static441.method5568("Failed to enter tk" + toolkit);
			return true;
		}
		Static441.method5568("Entered tk" + toolkit);
		// Toolkit 3 is session-only in the original dispatcher.
		if (toolkit != 3) {
			TextureOpBrightness.aClass50_Sub1_1.anInt3445 = toolkit;
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
		}
		return true;
	}
}
