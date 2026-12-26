package com.jagex.game.runetek5.client.window;

import java.awt.Insets;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameWindowTest {

	@Test
	void windowSizeAddsInsetsOnBothSides() {
		Insets insets = new Insets(10, 20, 30, 40);
		assertEquals(580, GameWindow.outerWidth(520, insets));
		assertEquals(630, GameWindow.outerHeight(590, insets));
	}
}
