package com.jagex.game.runetek5.client.window;

import com.jagex.game.runetek5.client.GameShell;
import com.jagex.game.runetek5.graphics.model.normal.ModelNormalsGL;
import java.awt.Color;
import java.awt.Frame;
import java.awt.Insets;

/** Builds the standalone AWT window around the game canvas. */
public final class GameWindow {

	private GameWindow() {
	}

	public static int outerWidth(int width, Insets insets) {
		return insets.left + width + insets.right;
	}

	public static int outerHeight(int height, Insets insets) {
		return insets.top + height + insets.bottom;
	}

	public static Frame open(GameShell shell, int width, int height) {
		Frame frame = new Frame();
		ModelNormalsGL.aFrame1 = frame;
		frame.setTitle("Jagex");
		// The game canvas is the windowed game's own size, which is not always
		// the window's: a resizable window the player enlarges keeps a fixed
		// 765x503 view centred in it, and everything the canvas does not cover
		// is painted in the frame's background. Left at the toolkit default
		// that is the system window colour - white on macOS, where the resize
		// first shows it - so the letterbox is set to black here, the colour
		// the canvas itself paints around the game view.
		frame.setBackground(Color.BLACK);
		frame.setResizable(true);
		frame.addWindowListener(shell);
		frame.setVisible(true);
		frame.toFront();
		Insets insets = frame.getInsets();
		frame.setSize(outerWidth(width, insets), outerHeight(height, insets));
		return frame;
	}
}
