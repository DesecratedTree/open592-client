package com.jagex.game.runetek5.client.runelite;

import java.util.Arrays;

/**
 * Opt-in frame interval sampler for desktop verification.
 *
 * <p>Recording is off until {@link #start(int, int)} is called. While on,
 * {@link #onFrame()} keeps one timestamp per frame and reports median and p95
 * frame time in milliseconds. It never allocates on the frame path.</p>
 */
public final class FrameTiming {

	public static final int MAX_SAMPLES = 600;

	private static final long[] intervals = new long[MAX_SAMPLES];

	private static volatile boolean active;

	private static volatile int warmup;

	private static volatile int wanted;

	private static volatile int collected;

	private static volatile long last;

	private static volatile boolean done;

	private FrameTiming() {
	}

	/** Starts sampling after {@code warmupFrames} ignored frames. */
	public static void start(int warmupFrames, int sampleFrames) {
		if (sampleFrames <= 0 || sampleFrames > MAX_SAMPLES) {
			throw new IllegalArgumentException("sampleFrames=" + sampleFrames);
		}
		synchronized (FrameTiming.class) {
			done = false;
			collected = 0;
			last = 0L;
			wanted = sampleFrames;
			warmup = Math.max(0, warmupFrames);
			active = true;
		}
	}

	static void onFrame() {
		if (!active) {
			return;
		}
		long now = System.nanoTime();
		long previous = last;
		last = now;
		if (done || previous == 0L) {
			return;
		}
		if (warmup > 0) {
			warmup = warmup - 1;
			return;
		}
		int index = collected;
		intervals[index] = now - previous;
		index++;
		collected = index;
		if (index >= wanted) {
			active = false;
			done = true;
		}
	}

	public static boolean isDone() {
		return done;
	}

	public static synchronized void cancel() {
		active = false;
		done = false;
		collected = 0;
		last = 0L;
	}

	/** Returns a one-line summary, or null while sampling is incomplete. */
	public static String summary() {
		if (!done) {
			return null;
		}
		int count = collected;
		long[] copy = Arrays.copyOf(intervals, count);
		Arrays.sort(copy);
		long median = copy[(count - 1) / 2];
		long p95 = copy[(int) Math.ceil(count * 0.95) - 1];
		long max = copy[count - 1];
		return "frames=" + count + " medianMs=" + millis(median) + " p95Ms=" + millis(p95)
				+ " maxMs=" + millis(max);
	}

	private static String millis(long nanos) {
		return String.format(java.util.Locale.ROOT, "%.2f", nanos / 1_000_000.0);
	}
}
