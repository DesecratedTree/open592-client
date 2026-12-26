package com.jagex.game.runetek5.client.cycle;

import com.jagex.game.runetek5.deob.Static411;
import com.jagex.game.runetek5.client.features.ClientFeatures;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientLoopTest {

	@Test
	void catchUpAndFocusResetKeepOneDrawPerFrame() {
		AtomicLong clock = new AtomicLong();
		FramePacer pacer = new FramePacer(clock::get);
		StringBuilder calls = new StringBuilder();
		int previous = Static411.anInt6741;
		Runnable frame = () -> ClientLoop.runFrame(pacer.ticksDue(20), () -> {
			Static411.anInt6741 = 0;
			calls.append('T');
		}, now -> calls.append('S'), () -> calls.append('D'), () -> calls.append('P'));
		try {
			clock.addAndGet(80_000_000L);
			frame.run();
			assertEquals("TTTTSDP", calls.toString());
			ClientFeatures.onFocusGained(pacer);
			clock.addAndGet(200_000_000L);
			frame.run();
			assertEquals("TTTTSDPSD", calls.toString());
			clock.addAndGet(20_000_000L);
			frame.run();
			assertEquals("TTTTSDPSDTSDP", calls.toString());
		} finally {
			Static411.anInt6741 = previous;
			FrameRateStats.reset();
		}
	}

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
