package com.jagex.game.runetek5.client.input.mouse;

import java.awt.event.InputEvent;

/** Pure AWT modifier and button mapping shared by the mouse event recorder. */
public final class MouseInput {

	public static final int BUTTON_LEFT = 1;
	public static final int BUTTON_MIDDLE = 2;
	public static final int BUTTON_RIGHT = 4;

	private MouseInput() {
	}

	/**
	 * Legacy AWT button masks overlap keyboard modifiers. Right wins over left,
	 * and either wins over middle.
	 */
	public static int buttonMask(int modifiers) {
		boolean left = (modifiers & InputEvent.BUTTON1_MASK) != 0;
		boolean middle = (modifiers & InputEvent.BUTTON2_MASK) != 0;
		boolean right = (modifiers & InputEvent.BUTTON3_MASK) != 0;
		if (right) {
			return BUTTON_RIGHT;
		}
		if (left) {
			return BUTTON_LEFT;
		}
		return middle ? BUTTON_MIDDLE : 0;
	}

	/** A release with no matching held bit releases every held button. */
	public static int releaseMask(int eventMask, int heldMask) {
		if ((eventMask & heldMask) == 0) {
			return heldMask;
		}
		return eventMask;
	}

	/** Returns the recorded press code, or -1 when the mask maps to no button. */
	public static int pressCode(int buttonMask) {
		if (buttonMask == BUTTON_LEFT) {
			return 0;
		}
		if (buttonMask == BUTTON_RIGHT) {
			return 2;
		}
		if (buttonMask == BUTTON_MIDDLE) {
			return 1;
		}
		return -1;
	}

	public static int releaseCode(int buttonBit) {
		if (buttonBit == BUTTON_LEFT) {
			return 3;
		}
		if (buttonBit == BUTTON_RIGHT) {
			return 5;
		}
		if (buttonBit == BUTTON_MIDDLE) {
			return 4;
		}
		return -1;
	}
}
