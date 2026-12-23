package com.jagex.game.runetek5.client.frame;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CanvasLayoutTest {

	@Test
	void syncUsesElapsedTimeWithoutCatchUpBursts() {
		CanvasLayout layout = new CanvasLayout();
		assertFalse(layout.syncDue(999));
		assertTrue(layout.syncDue(1000));
		assertFalse(layout.syncDue(1000));
		assertTrue(layout.syncDue(5500));
		assertFalse(layout.syncDue(6499));
		assertTrue(layout.syncDue(6500));
	}
}
