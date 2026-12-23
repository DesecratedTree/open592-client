package com.jagex.game.runetek5.client.cycle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientLoopTest {

	@Test
	void drawsEveryFrameAndPumpsOnceAfterExecutedTicks() {
		StringBuilder calls = new StringBuilder();
		FrameRateStats.reset();
		try {
			ClientLoop.present(0, 100, calls::append, () -> calls.append('D'), () -> calls.append('P'));
			assertEquals("100D", calls.toString());
			ClientLoop.present(4, 1100, calls::append, () -> calls.append('D'), () -> calls.append('P'));
			assertEquals("100D1100DP", calls.toString());
			assertTrue(FrameRateStats.getOverlayText().startsWith("Fps:1 Tps:4 "));
		} finally {
			FrameRateStats.reset();
		}
	}
}
