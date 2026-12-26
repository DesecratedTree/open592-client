package com.jagex.game.runetek5.client.lifecycle;

import com.jagex.game.runetek5.client.frame.CanvasLayout;
import com.jagex.game.runetek5.client.input.CanvasInput;
import com.jagex.game.runetek5.core.time.Class168;
import com.jagex.game.runetek5.client.GameShell;
import com.jagex.game.runetek5.client.features.ClientFeatures;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class174;
import com.jagex.game.runetek5.deob.Class259;
import com.jagex.game.runetek5.deob.Class99_Sub1;
import com.jagex.game.runetek5.deob.Static173;
import com.jagex.game.runetek5.graphics.FramebufferCompositor;
import com.jagex.game.runetek5.graphics.model.normal.ModelNormalsGL;
import com.jagex.game.runetek5.sign.SignedResource;
import org.openrs2.deob.annotation.Pc;

/** Coordinates applet stop/destroy requests with cleanup on the game thread. */
public final class ShutdownCoordinator {

	private static final long STOP_DELAY_MS = 4000L;
	private static final long DESTROY_WAIT_MS = 5000L;

	private ShutdownCoordinator() {
	}

	private static boolean active(GameShell shell) {
		return Class174.anApplet_Sub1_2 == shell && !FramebufferCompositor.aBoolean675;
	}

	public static void stop(GameShell shell) {
		if (active(shell)) {
			Static173.aLong118 = Class168.now() + STOP_DELAY_MS;
		}
	}

	public static void destroy(GameShell shell, Runnable shutdown) {
		if (active(shell)) {
			Static173.aLong118 = Class168.now();
			Class259.method5503(DESTROY_WAIT_MS);
			Class99_Sub1.aClass66_5 = null;
			shutdown.run();
		}
	}

	// Mark shutdown before applet.destroy() can re-enter the shell. Never hold the lock while waiting.
	static boolean begin(Object shell) {
		synchronized (shell) {
			if (FramebufferCompositor.aBoolean675) {
				return false;
			}
			FramebufferCompositor.aBoolean675 = true;
			return true;
		}
	}

	public static void shutdown(GameShell shell, boolean clean, Runnable releaseGame, Runnable quitNative, Runnable finish) {
		if (!begin(shell)) {
			return;
		}
		ClientFeatures.savePreferences();
		if (Class126.aClass66_4.anApplet1 != null) {
			Class126.aClass66_4.anApplet1.destroy();
		}
		try {
			releaseGame.run();
		} catch (Exception ignored) {
			// Continue releasing native and AWT resources.
		} finally {
			CanvasInput.shutdown();
		}
		quitNative.run();
		awaitUnload();
		detachCanvas(shell);
		closeSignLink();
		finish.run();
		if (ModelNormalsGL.aFrame1 != null) {
			try {
				System.exit(0);
			} catch (Throwable ignored) {
				// A hosted client may disallow process exit.
			}
		}
		System.out.println("Shutdown complete - clean:" + clean);
	}

	private static void awaitUnload() {
		@Pc(48) SignedResource request = Class126.aClass66_4.method1746(Class174.anApplet_Sub1_2.getClass());
		while (request.anInt5760 == 0) {
			Class259.method5503(100L);
		}
	}

	private static void detachCanvas(GameShell shell) {
		try {
			CanvasLayout.detach(shell);
		} catch (@Pc(75) Exception ignored) {
			// Finish releasing SignLink even when the host already removed the canvas.
		}
	}

	private static void closeSignLink() {
		if (Class126.aClass66_4 != null) {
			try {
				Class126.aClass66_4.method1732();
			} catch (@Pc(83) Exception ignored) {
			}
		}
	}
}
