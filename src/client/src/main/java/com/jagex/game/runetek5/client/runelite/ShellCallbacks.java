package com.jagex.game.runetek5.client.runelite;

import java.awt.Graphics;

import net.runelite.client.callback.Hooks;

/**
 * Bridges the game frame into the shell's {@link Hooks} callbacks.
 *
 * <p>{@code Hooks} is the fork's whole per-frame callback surface: it posts
 * {@code ClientTick}, {@code GameTick}, {@code BeforeRender} and
 * {@code PostClientTick}, runs the client-thread queue, ticks the scheduler and
 * infoboxes, and draws every overlay layer. Upstream reaches it from its
 * mixins; this client has no mixins, so the frame seam calls it directly.
 *
 * <p>Installed by {@link RuneLiteBootstrap} once the injector exists and
 * cleared when the shell stops. Every entry point is a no-op while nothing is
 * installed, so the stock path never runs shell code, and a failing callback is
 * reported and contained instead of taking the game loop down.
 */
public final class ShellCallbacks {

	/** How many callback failures are reported before staying quiet. */
	private static final int MAX_REPORTS = 5;

	private static volatile Hooks hooks;

	private static int reports;

	private ShellCallbacks() {
	}

	/** Installs the shell's callbacks; null clears them. */
	public static void install(Hooks value) {
		hooks = value;
	}

	public static void uninstall() {
		hooks = null;
	}

	public static boolean isInstalled() {
		return hooks != null;
	}

	/**
	 * Runs once per frame on the game thread: the shell's client tick, game
	 * tick, deferred events, scheduled tasks and queued client-thread work.
	 */
	public static void clientMainLoop() {
		Hooks current = hooks;
		if (current == null) {
			return;
		}
		try {
			current.clientMainLoop();
		} catch (Throwable error) {
			report("client main loop", error);
		}
	}

	/** Marks a completed server NPC update for the next RuneLite game tick. */
	public static void npcUpdate() {
		Hooks current = hooks;
		if (current != null) {
			try {
				current.updateNpcs();
			} catch (Throwable error) {
				report("NPC update", error);
			}
		}
	}

	/**
	 * Draws the shell's overlay layers over the finished frame.
	 *
	 * <p>The graphics are the caller's: the GL compositor's off-screen image, or
	 * the canvas' own graphics on the software toolkit. The shell only paints and
	 * returns, and the caller disposes them.
	 */
	public static void endFrame(Graphics graphics) {
		Hooks current = hooks;
		if (current == null || graphics == null) {
			return;
		}
		try {
			current.draw(null, graphics, 0, 0);
		} catch (Throwable error) {
			report("overlay draw", error);
		}
	}

	/**
	 * Draws the layers the end of the frame still owns - {@code ABOVE_WIDGETS} and
	 * {@code ALWAYS_ON_TOP} - over the frame. The scene and interface layers have
	 * seams of their own inside it.
	 */
	public static void endFrameRemainder(Graphics graphics) {
		Hooks current = hooks;
		if (current == null || graphics == null) {
			return;
		}
		try {
			current.drawRemainingLayers(graphics);
		} catch (Throwable error) {
			report("overlay draw", error);
		}
	}

	/** Draws {@code ABOVE_SCENE} at its seam, once the 3D scene is complete. */
	public static void scene(Graphics graphics) {
		Hooks current = hooks;
		if (current == null || graphics == null) {
			return;
		}
		try {
			current.drawScene(graphics);
		} catch (Throwable error) {
			report("scene overlay draw", error);
		}
	}

	/** Draws {@code UNDER_WIDGETS} after the overheads and before the widgets. */
	public static void aboveOverheads(Graphics graphics) {
		Hooks current = hooks;
		if (current == null || graphics == null) {
			return;
		}
		try {
			current.drawAboveOverheads(graphics);
		} catch (Throwable error) {
			report("overhead overlay draw", error);
		}
	}

	/** Draws the overlays pinned to the interface that has just been drawn. */
	public static void interfaceDrawn(Graphics graphics, int interfaceId) {
		Hooks current = hooks;
		if (current == null || graphics == null) {
			return;
		}
		try {
			current.drawInterface(graphics, interfaceId);
		} catch (Throwable error) {
			report("interface overlay draw", error);
		}
	}

	private static void report(String stage, Throwable error) {
		if (reports++ >= MAX_REPORTS) {
			return;
		}
		System.err.println("[runelite] " + stage + " failed: " + error);
		error.printStackTrace();
	}

	static void resetForTest() {
		hooks = null;
		reports = 0;
	}
}
