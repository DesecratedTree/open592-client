package com.jagex.game.runetek5.graphics;

import java.awt.Canvas;
import java.awt.Graphics;
import java.awt.image.BufferStrategy;

import com.jagex.game.runetek5.EnvironmentContext;

/**
 * Presents the Java rasteriser's finished frame through an AWT back buffer.
 *
 * <p>Drawing the surface image straight to {@link Canvas#getGraphics()} is a
 * single-buffered blit: with the render loop running at its frame ceiling the
 * window can present the clear, a half-written frame or the previous frame
 * between blits, which reads as heavy flicker. A {@link BufferStrategy} gives
 * the software path the same complete-frame presentation the GL swap chain
 * has: draw into the back buffer, then {@code show()} once.
 *
 * <p>The strategy is created lazily because a {@link Canvas} only has a peer
 * once it is displayable. If it cannot be created (an offscreen canvas, a
 * toolkit that refuses back buffers), {@link #present} returns false and the
 * caller keeps its direct-blit fallback.
 */
public final class SoftwarePresenter {

	private final Canvas canvas;

	private BufferStrategy strategy;

	private boolean ignoreRepaint;

	public SoftwarePresenter(Canvas canvas) {
		this.canvas = canvas;
	}

	/**
	 * Draws one complete frame and flips it.
	 *
	 * @return false when no back buffer is available; the caller must fall
	 * back to drawing directly
	 */
	public boolean present(EnvironmentContext surface) {
		if (surface == null) {
			return false;
		}
		BufferStrategy strategy = strategy();
		if (strategy == null) {
			return false;
		}
		do {
			do {
				Graphics graphics = strategy.getDrawGraphics();
				try {
					surface.method4608(graphics);
				} finally {
					graphics.dispose();
				}
			} while (strategy.contentsRestored());
			strategy.show();
		} while (strategy.contentsLost());
		return true;
	}

	/**
	 * Returns the canvas' strategy, creating it once the canvas has a peer.
	 * An existing strategy (for example from an earlier software toolkit on
	 * the same canvas) is reused rather than created again.
	 */
	private BufferStrategy strategy() {
		if (this.strategy != null) {
			return this.strategy;
		}
		if (this.canvas == null || !this.canvas.isDisplayable()) {
			return null;
		}
		try {
			BufferStrategy existing = this.canvas.getBufferStrategy();
			// Stop AWT from painting its own frames over the back buffer; the
			// render loop is the only publisher while software runs.
			this.canvas.setIgnoreRepaint(true);
			this.ignoreRepaint = true;
			if (existing == null) {
				this.canvas.createBufferStrategy(2);
				existing = this.canvas.getBufferStrategy();
			}
			this.strategy = existing;
			return existing;
		} catch (Throwable ignored) {
			return null;
		}
	}

	/**
	 * Gives AWT repainting back when the software toolkit stops, so a switch
	 * to the GL toolkit does not leave the canvas ignoring paints.
	 */
	public void release() {
		if (this.ignoreRepaint && this.canvas != null) {
			try {
				this.canvas.setIgnoreRepaint(false);
			} catch (Throwable ignored) {
			}
		}
		this.strategy = null;
		this.ignoreRepaint = false;
	}
}
