package com.jagex.game.runetek5.client.diagnostics;

import com.jagex.game.runetek5.client.window.Static458;
import com.jagex.game.runetek5.ParticleList;
import com.jagex.game.runetek5.client.GameShell;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.toolkit.opengl.buffer.Class64_Sub1;
import java.net.URL;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Shared failure paths for startup, the game tick and the frame renderer. */
public final class ClientErrorHandler {

	private ClientErrorHandler() {
	}

	static boolean nativeAllocationFailure(String message) {
		return message != null && message.startsWith("native");
	}

	public static void recover(OutOfMemoryError failure, Supplier<String> context) {
		if (!nativeAllocationFailure(failure.getMessage())) {
			throw failure;
		}
		ParticleList.method3551(0);
		Class64_Sub1.method1654(failure, failure.getMessage() + " (Recovered) " + context.get());
	}

	public static void crash(Throwable failure, String context, Consumer<String> error) {
		Class64_Sub1.method1654(failure, context);
		error.accept("crash");
	}

	public static void show(GameShell shell, String code) {
		String page = "error_game_" + code;
		System.out.println(page);
		try {
			Static458.method2593(Class126.aClass66_4.anApplet1, "loggedout");
		} catch (Throwable ignored) {
			// JavaScript may be unavailable in a standalone launch.
		}
		try {
			shell.getAppletContext().showDocument(new URL(shell.getCodeBase(), page + ".ws"), "_top");
		} catch (Exception ignored) {
			// The host may not support browser navigation.
		}
	}
}
