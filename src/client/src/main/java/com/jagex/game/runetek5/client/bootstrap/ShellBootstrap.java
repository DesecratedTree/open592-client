package com.jagex.game.runetek5.client.bootstrap;

import com.jagex.game.runetek5.cache.FileOnDisk;
import com.jagex.game.runetek5.cache.node.GpuPointLight;
import com.jagex.game.runetek5.client.GameShell;
import com.jagex.game.runetek5.client.diagnostics.ClientErrorHandler;
import com.jagex.game.runetek5.core.io.BufferedSocket;
import com.jagex.game.runetek5.deob.Class120_Sub1;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class174;
import com.jagex.game.runetek5.deob.Class259;
import com.jagex.game.runetek5.graphics.map.worldmap.Class4_Sub41;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub37;
import com.jagex.game.runetek5.toolkit.opengl.buffer.Class64_Sub1;
import com.jagex.game.runetek5.deob.Class99_Sub1;
import com.jagex.game.runetek5.deob.Static17;
import com.jagex.game.runetek5.client.window.GameWindow;
import com.jagex.game.runetek5.graphics.model.particle.EffectiveVertex;
import com.jagex.game.runetek5.sign.SignLink;
import com.jagex.game.runetek5.sign.SignedResource;
import java.util.function.Consumer;

/** Starts either the hosted applet or the standalone AWT client. */
public final class ShellBootstrap {

	private ShellBootstrap() {
	}

	public static void applet(GameShell shell, int cacheId, int height, int width, Consumer<String> error) {
		try {
			if (Class174.anApplet_Sub1_2 != null) {
				if (++Class4_Sub41.anInt6704 >= 3) {
					error.accept("alreadyloaded");
				} else {
					shell.getAppletContext().showDocument(shell.getDocumentBase(), "_self");
				}
				return;
			}
			configure(shell, width, height);
			if (Class126.aClass66_4 == null) {
				install(new SignLink(shell, cacheId, null, 0));
			}
			startThread(shell);
		} catch (Throwable failure) {
			ClientErrorHandler.crash(failure, null, error);
		}
	}

	public static void standalone(GameShell shell, String game, int cacheId) {
		try {
			configure(shell, 1024, 768);
			openWindow(shell);
			install(new SignLink(null, cacheId, game, 30));
			startThread(shell);
		} catch (Exception failure) {
			Class64_Sub1.method1654(failure, null);
		}
	}

	private static void configure(GameShell shell, int width, int height) {
		Class120_Sub1.anInt5363 = 0;
		FileOnDisk.anInt4424 = 0;
		Class174.anApplet_Sub1_2 = shell;
		EffectiveVertex.anInt5346 = height;
		Static17.anInt222 = height;
		BufferedSocket.anInt178 = 592;
		GpuPointLight.anInt2881 = width;
		Class4_Sub6_Sub37.anInt7000 = width;
	}

	private static void openWindow(GameShell shell) {
		GameWindow.open(shell, Class4_Sub6_Sub37.anInt7000, Static17.anInt222);
	}

	public static void install(SignLink link) {
		Class126.aClass66_4 = link;
		Class99_Sub1.aClass66_5 = link;
	}

	private static void startThread(GameShell shell) {
		SignedResource thread = Class126.aClass66_4.method1741(1, shell);
		while (thread.anInt5760 == 0) {
			Class259.method5503(10L);
		}
	}
}
