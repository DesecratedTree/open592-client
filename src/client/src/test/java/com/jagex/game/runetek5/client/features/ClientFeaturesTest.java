package com.jagex.game.runetek5.client.features;

import java.util.concurrent.atomic.AtomicLong;

import com.jagex.game.runetek5.client.cycle.FramePacer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientFeaturesTest {

	@Test
	void startAndFocusDiscardPausedTimeOnlyOnNextLoopIteration() {
		AtomicLong clock = new AtomicLong();
		FramePacer pacer = new FramePacer(clock::get);
		ClientFeatures.onStart(pacer);
		clock.addAndGet(200_000_000L);
		assertEquals(0, pacer.ticksDue(20));
		clock.addAndGet(20_000_000L);
		assertEquals(1, pacer.ticksDue(20));
		ClientFeatures.onFocusGained(pacer);
		clock.addAndGet(200_000_000L);
		assertEquals(0, pacer.ticksDue(20));
		clock.addAndGet(20_000_000L);
		assertEquals(1, pacer.ticksDue(20));
	}
}
