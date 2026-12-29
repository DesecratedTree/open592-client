package com.jagex.game.runetek5.client.bootstrap;

import com.jagex.game.runetek5.client.GameShell;
import com.jagex.game.runetek5.client.config.LaunchConfig;
import com.jagex.game.runetek5.config.mapsprite.MapSpriteType;
import com.jagex.game.runetek5.config.midi.SoundBankCache;
import com.jagex.game.runetek5.core.io.BufferedSocket;
import com.jagex.game.runetek5.scene.tile.Class16_Sub4_Sub3;
import com.jagex.game.runetek5.deob.Class189;
import com.jagex.game.runetek5.scene.light.Class191;
import com.jagex.game.runetek5.deob.Class222;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub8;
import com.jagex.game.runetek5.deob.Static107;
import com.jagex.game.runetek5.deob.Static133;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.sign.SignLink;
import com.jagex.game.runetek5.toolkit.opengl.effect.ReflectiveRipplingWaterEffect;

/** Publishes the initial game and JS5 endpoints before either connection runs. */
public final class ConnectionSettings {

	private ConnectionSettings() {
	}

	/** Preserves the original applet host suffix rules. */
	public static boolean hostAllowed(String hostname) {
		String host = hostname.toLowerCase();
		if (host.equals("jagex.com") || host.endsWith(".jagex.com")
				|| host.equals("runescape.com") || host.endsWith(".runescape.com")
				|| host.equals("stellardawn.com") || host.endsWith(".stellardawn.com")
				|| host.endsWith("127.0.0.1")) {
			return true;
		}
		int end = host.length();
		while (end > 0 && host.charAt(end - 1) >= '0' && host.charAt(end - 1) <= '9') {
			end--;
		}
		return host.substring(0, end).endsWith("192.168.1.");
	}

	static void configure(GameShell shell) {
		if (GlToolkit.aClass219_2 == Class222.aClass219_6) {
			BufferedSocket.aString4 = shell.getCodeBase().getHost();
			Static133.anInt2755 = LaunchConfig.gamePort();
			ReflectiveRipplingWaterEffect.anInt154 = Static133.anInt2755;
		} else if (Class16_Sub4_Sub3.method3034(GlToolkit.aClass219_2)) {
			BufferedSocket.aString4 = shell.getCodeBase().getHost();
			Static133.anInt2755 = Static107.anInt2335 + 40000;
			ReflectiveRipplingWaterEffect.anInt154 = Static107.anInt2335 + 50000;
		} else if (GlToolkit.aClass219_2 == SoundBankCache.MODE_WHERE_WTQA) {
			Static133.anInt2755 = Static107.anInt2335 + 40000;
			BufferedSocket.aString4 = "127.0.0.1";
			ReflectiveRipplingWaterEffect.anInt154 = Static107.anInt2335 + 50000;
		}
		Class189.anInt5435 = Static133.anInt2755;
		Class191.aString54 = BufferedSocket.aString4;
		Class4_Sub6_Sub8.anInt1949 = ReflectiveRipplingWaterEffect.anInt154;
		Class189.anInt5436 = Static133.anInt2755;
		if (SignLink.anInt1987 == 3) {
			MapSpriteType.anInt1028 = Static107.anInt2335;
		}
	}
}
