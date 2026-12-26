package com.jagex.game.runetek5.graphics;

/**
 * The graphics modes the client resolves at startup.
 *
 * <p>Safe mode is the pure-Java rasteriser. High detail and standard detail
 * both run on the OpenGL toolkit; the mode value still reaches the renderer
 * through {@code Packet.anInt2973}, where it selects the feature rows each
 * detail level draws. Mode 3 is not a mode this port builds and is rejected
 * by {@link Toolkit#method4241}.
 */
public final class GraphicsMode {

	/** The pure-Java renderer (safe mode). */
	public static final int SAFE = 0;

	/** The full OpenGL renderer. */
	public static final int HIGH_DETAIL = 1;

	/** The reduced OpenGL renderer. */
	public static final int STANDARD_DETAIL = 2;

	private GraphicsMode() {
	}

	/**
	 * @param mode the resolved graphics mode
	 * @return whether the OpenGL toolkit draws this mode
	 */
	public static boolean accelerated(int mode) {
		return mode == HIGH_DETAIL || mode == STANDARD_DETAIL;
	}
}
