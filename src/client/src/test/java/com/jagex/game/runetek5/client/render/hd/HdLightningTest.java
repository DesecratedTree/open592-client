package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HdLightningTest {
	private static final HdEnvironment OUTDOOR = HdEnvironment.select(3064, 3128, 0, false, 0.8F,
			new float[] {1F, 2F, 3F});

	private static HdSettings options(boolean enabled, int rain, int lightning) {
		return new HdSettings(enabled, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, rain, 0, lightning);
	}

	private static long strikeTime(HdEnvironment env, int lightning, long from) {
		for (long millis = from; millis < from + 60000L; millis += 2L) {
			if (HdLightning.select(options(true, 50, lightning), env, millis).flash > 0F) {
				return millis;
			}
		}
		throw new AssertionError("No lightning strike in 60 s");
	}

	@Test
	void gatingRequiresOutdoorRainAndEnabledLightning() {
		HdSettings on = options(true, 50, 50);
		assertTrue(HdLightning.eligible(on, OUTDOOR));
		assertFalse(HdLightning.eligible(options(false, 50, 50), OUTDOOR));
		assertFalse(HdLightning.eligible(options(true, 0, 50), OUTDOOR));
		assertFalse(HdLightning.eligible(options(true, 50, 0), OUTDOOR));
		HdEnvironment interior = HdEnvironment.select(3064, 3128, 0, false, 0F, null);
		HdEnvironment underwater = HdEnvironment.select(3064, 3128, 0, true, 0.8F, new float[] {1F, 2F, 3F});
		assertEquals(HdEnvironment.Kind.INTERIOR, interior.getKind());
		assertEquals(HdEnvironment.Kind.UNDERWATER, underwater.getKind());
		for (HdEnvironment blocked : new HdEnvironment[] {interior, underwater}) {
			assertFalse(HdLightning.eligible(on, blocked));
			for (long millis = 0; millis < 60000L; millis += 250L) {
				assertSame(HdLightning.NONE, HdLightning.select(on, blocked, millis));
			}
		}
		assertEquals(HdLightning.NONE, HdLightning.select(null, OUTDOOR, 1000L));
		assertEquals(HdLightning.NONE, HdLightning.select(on, null, 1000L));
		for (HdSettings gated : new HdSettings[] {options(false, 50, 50), options(true, 0, 50),
				options(true, 50, 0)}) {
			for (long millis = 0; millis < 60000L; millis += 250L) {
				assertSame(HdLightning.NONE, HdLightning.select(gated, OUTDOOR, millis));
			}
		}
	}

	@Test
	void envelopeStaysBoundedAndDecaysToZero() {
		assertEquals(0F, HdLightning.envelope(-1F));
		assertEquals(0F, HdLightning.envelope(0F));
		assertEquals(0F, HdLightning.envelope(HdLightning.STRIKE_MILLIS));
		assertEquals(0F, HdLightning.envelope(1000F));
		float previous = HdLightning.envelope(10F);
		float peak = 0F;
		for (int i = 0; i <= HdLightning.STRIKE_MILLIS * 2; i++) {
			float time = i * 0.5F;
			float value = HdLightning.envelope(time);
			assertTrue(value >= 0F && value <= 1F, "Envelope out of range at " + time);
			peak = Math.max(peak, value);
			if (time > 10F && time < 110F) {
				assertTrue(value <= previous + 0.0001F, "First pulse did not decay at " + time);
			}
			previous = value;
		}
		assertEquals(1F, peak, 0.00001F);
		assertTrue(HdLightning.envelope(10F) > HdLightning.envelope(60F));
		assertTrue(HdLightning.envelope(60F) > HdLightning.envelope(109F));
		assertEquals(0F, HdLightning.envelope(110F));
		assertTrue(HdLightning.envelope(122F) > 0F);
		assertTrue(HdLightning.envelope(130F) > HdLightning.envelope(180F));
		assertTrue(HdLightning.envelope(180F) > HdLightning.envelope(229F));
		assertTrue(HdLightning.envelope(252F) > 0F);
		assertTrue(HdLightning.envelope(260F) > HdLightning.envelope(310F));
		assertTrue(HdLightning.envelope(310F) > HdLightning.envelope(359F));
		assertEquals(0F, HdLightning.envelope(360F));
	}

	@Test
	void strikesAreDeterministicBoundedAndRateLimited() {
		long start = strikeTime(OUTDOOR, 100, 0L);
		HdLightning first = HdLightning.select(options(true, 50, 100), OUTDOOR, start);
		HdLightning again = HdLightning.select(options(true, 50, 100), OUTDOOR, start);
		assertTrue(first.flash > 0F);
		assertEquals(first.flash, again.flash, 0F);
		assertEquals(first.dirX, again.dirX, 0F);
		assertEquals(first.dirZ, again.dirZ, 0F);
		assertEquals(first.seed, again.seed, 0F);
		assertEquals(1F, first.dirX * first.dirX + first.dirZ * first.dirZ, 0.0001F);
		assertTrue(first.seed >= 0F && first.seed < 1F);
		int activeSlots = 0;
		long activeSlot = -1L;
		for (long millis = 0; millis < 60000L; millis += 2L) {
			HdLightning state = HdLightning.select(options(true, 50, 100), OUTDOOR, millis);
			assertTrue(state.flash >= 0F && state.flash <= 1F);
			if (state.flash > 0F) {
				assertEquals(1F, state.dirX * state.dirX + state.dirZ * state.dirZ, 0.0001F);
				long slot = millis / HdLightning.SLOT_MILLIS;
				if (slot != activeSlot) {
					activeSlot = slot;
					activeSlots++;
				}
			}
		}
		assertTrue(activeSlots > 0 && activeSlots <= 60000 / HdLightning.SLOT_MILLIS);
	}

	@Test
	void rateLimitKeepsPulsesWithinThreePerSecond() {
		assertTrue(HdLightning.MIN_STRIKE_GAP_MILLIS >= 1000);
		long[] pulseStarts = new long[512];
		int count = 0;
		boolean active = false;
		for (long millis = 0; millis < 60000L; millis++) {
			boolean now = HdLightning.select(options(true, 50, 100), OUTDOOR, millis).flash > 0F;
			if (now && !active) {
				assertTrue(count < pulseStarts.length, "Too many pulses to buffer");
				pulseStarts[count++] = millis;
			}
			active = now;
		}
		assertTrue(count >= 6, "Expected several flashes, got " + count);
		for (int i = 0; i < count; i++) {
			int inWindow = 0;
			for (int j = i; j < count && pulseStarts[j] < pulseStarts[i] + 1000L; j++) {
				inWindow++;
			}
			assertTrue(inWindow <= 3, "Flashes in one second at " + pulseStarts[i] + ": " + inWindow);
		}
	}

	@Test
	void intensityRaisesFrequencyAndBrightness() {
		HdEnvironment env = OUTDOOR;
		long start = -1L;
		for (long millis = 0; millis < 120000L && start < 0L; millis += 2L) {
			if (HdLightning.select(options(true, 50, 100), env, millis).flash > 0F
					&& HdLightning.select(options(true, 50, 50), env, millis).flash > 0F) {
				start = millis;
			}
		}
		assertTrue(start >= 0L);
		float full = HdLightning.select(options(true, 50, 100), env, start).flash;
		float half = HdLightning.select(options(true, 50, 50), env, start).flash;
		assertTrue(full > 0F);
		assertTrue(half > 0F && half <= full);
		float fullTotal = 0F;
		float halfTotal = 0F;
		for (long millis = 0; millis < 120000L; millis += 10L) {
			fullTotal += HdLightning.select(options(true, 50, 100), env, millis).flash;
			halfTotal += HdLightning.select(options(true, 50, 50), env, millis).flash;
		}
		assertTrue(fullTotal > halfTotal && halfTotal > 0F);
	}

	@Test
	void scheduleWrapsHourlyRegionsAndNegativeTime() {
		long time = strikeTime(OUTDOOR, 100, 0L);
		HdLightning atTime = HdLightning.select(options(true, 50, 100), OUTDOOR, time);
		assertTrue(atTime.flash > 0F);
		HdLightning nextHour = HdLightning.select(options(true, 50, 100), OUTDOOR,
				time + HdLightning.REPEAT_MILLIS);
		assertEquals(atTime.flash, nextHour.flash, 0F);
		assertEquals(atTime.seed, nextHour.seed, 0F);
		HdLightning beforeEpoch = HdLightning.select(options(true, 50, 100), OUTDOOR, time - HdLightning.REPEAT_MILLIS);
		assertEquals(atTime.flash, beforeEpoch.flash, 0F);
		HdEnvironment other = HdEnvironment.select(3200, 3200, 0, false, 0.8F, new float[] {1F, 2F, 3F});
		boolean differs = false;
		for (long millis = 0; millis < 120000L; millis += 2L) {
			HdLightning a = HdLightning.select(options(true, 50, 100), OUTDOOR, millis);
			HdLightning b = HdLightning.select(options(true, 50, 100), other, millis);
			if (a.flash != b.flash || a.seed != b.seed || a.dirX != b.dirX) {
				differs = true;
				break;
			}
		}
		assertTrue(differs, "Lightning schedule ignored the region");
	}
}
