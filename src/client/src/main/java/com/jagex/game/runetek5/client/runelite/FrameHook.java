package com.jagex.game.runetek5.client.runelite;

/**
 * The frame boundary the RuneLite shell hangs from.
 *
 * <p>{@code GameShell.method892()} draws one frame; {@link #beginFrame()} is
 * called at the top of it, before anything is drawn, so queued client-thread
 * work and the shell's tick callbacks see the state the frame is about to
 * render. The overlay half of the frame is not here: this client presents
 * through OpenGL, so the overlays are composited into the frame just before the
 * swap ({@link OverlayCompositor#compose}), not painted over the window after it.
 *
 * <p>When the port is not running the call is one volatile read, which is why
 * the stock path keeps its timing.
 */
public final class FrameHook {

	private FrameHook() {
	}

	/** Runs once per frame, on the game thread, before the frame is drawn. */
	public static void beginFrame() {
		FrameTiming.onFrame();
		if (!RuneLiteBootstrap.isRunning()) {
			return;
		}
		ClientThreadBridge.markClientThread();
		ClientThreadBridge.drain();
		com.jagex.game.runetek5.client.render.gpu.GpuController.beginFrame();
		ShellCallbacks.clientMainLoop();
	}
}
