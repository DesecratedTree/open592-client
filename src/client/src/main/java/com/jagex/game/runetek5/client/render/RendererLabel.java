package com.jagex.game.runetek5.client.render;

import com.jagex.game.runetek5.graphics.GraphicsMode;

/**
 * Names the renderer the client's frames are actually painted with, for the
 * displayfps overlay.
 *
 * <p>{@code Packet.anInt2973} already holds the resolved graphics mode: the
 * toolkit setup stores the mode it ended up building with, and its fallback
 * path rewrites the mode to 0 when the OpenGL toolkit cannot start. So high
 * detail (1) and standard detail (2) mean the GL toolkit is drawing, and every
 * other value — safe mode (0), an unsupported mode or the pre-init -1 — means
 * the Java software renderer. The overlay reads that value rather than keeping
 * a second copy that could drift.</p>
 */
public final class RendererLabel {

	/** The LWJGL OpenGL toolkit ({@code GlToolkit}). */
	public static final String OPENGL = "OpenGL";

	/** The pure-Java rasteriser ({@code JavaToolkit}). */
	public static final String SOFTWARE = "Software";

	private RendererLabel() {
	}

	/**
	 * @param graphicsMode the resolved mode from {@code Packet.anInt2973}
	 * @return {@link #OPENGL} for the GL toolkit, {@link #SOFTWARE} otherwise
	 */
	public static String of(int graphicsMode) {
		return GraphicsMode.accelerated(graphicsMode) ? OPENGL : SOFTWARE;
	}
}
