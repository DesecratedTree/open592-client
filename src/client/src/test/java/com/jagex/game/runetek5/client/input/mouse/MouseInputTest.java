package com.jagex.game.runetek5.client.input.mouse;

import java.awt.event.InputEvent;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MouseInputTest {

	@Test
	void buttonPrecedenceMatchesTheLegacyMapping() {
		int left = InputEvent.BUTTON1_MASK;
		int middle = InputEvent.BUTTON2_MASK;
		int right = InputEvent.BUTTON3_MASK;
		assertEquals(0, MouseInput.buttonMask(0));
		assertEquals(MouseInput.BUTTON_RIGHT, MouseInput.buttonMask(right));
		assertEquals(MouseInput.BUTTON_MIDDLE, MouseInput.buttonMask(middle));
		assertEquals(MouseInput.BUTTON_LEFT, MouseInput.buttonMask(left));
		assertEquals(MouseInput.BUTTON_RIGHT, MouseInput.buttonMask(left | right));
		assertEquals(MouseInput.BUTTON_LEFT, MouseInput.buttonMask(left | middle));
		assertEquals(MouseInput.BUTTON_RIGHT, MouseInput.buttonMask(right | middle));
		assertEquals(MouseInput.BUTTON_RIGHT, MouseInput.buttonMask(left | right | middle));
	}

	@Test
	void releaseFallsBackToEveryHeldButton() {
		assertEquals(MouseInput.BUTTON_LEFT | MouseInput.BUTTON_RIGHT,
				MouseInput.releaseMask(MouseInput.BUTTON_MIDDLE,
						MouseInput.BUTTON_LEFT | MouseInput.BUTTON_RIGHT));
		assertEquals(MouseInput.BUTTON_LEFT,
				MouseInput.releaseMask(MouseInput.BUTTON_LEFT,
						MouseInput.BUTTON_LEFT | MouseInput.BUTTON_RIGHT));
		assertEquals(0, MouseInput.releaseMask(0, 0));
	}

	@Test
	void pressAndReleaseCodesCoverEveryButton() {
		assertEquals(0, MouseInput.pressCode(MouseInput.BUTTON_LEFT));
		assertEquals(1, MouseInput.pressCode(MouseInput.BUTTON_MIDDLE));
		assertEquals(2, MouseInput.pressCode(MouseInput.BUTTON_RIGHT));
		assertEquals(-1, MouseInput.pressCode(0));
		assertEquals(-1, MouseInput.pressCode(3));
		assertEquals(3, MouseInput.releaseCode(MouseInput.BUTTON_LEFT));
		assertEquals(4, MouseInput.releaseCode(MouseInput.BUTTON_MIDDLE));
		assertEquals(5, MouseInput.releaseCode(MouseInput.BUTTON_RIGHT));
		assertEquals(-1, MouseInput.releaseCode(0));
	}
}
