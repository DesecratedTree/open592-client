package com.jagex.game.runetek5.client.runelite;

import java.util.function.Consumer;

/**
 * The one place the deob side is allowed to hand an event to the shell.
 *
 * <p>The ported bridge used to reach the injector directly, which meant a deob
 * call site could not be exercised without a live shell. This seam holds a
 * plain sink instead: the bootstrap installs the real event bus, a test installs
 * a recorder, and with nothing installed every hook is a no-op. That keeps the
 * stock {@code --vanilla} path and plain unit tests free of deob statics.
 */
public final class RuneLiteEvents {

	private static volatile Consumer<Object> sink;

	private RuneLiteEvents() {
	}

	/** Installs the sink that receives every hook event. */
	public static void install(Consumer<Object> consumer) {
		sink = consumer;
	}

	/** Removes the sink; hooks go inert. */
	public static void clear() {
		sink = null;
	}

	public static boolean isActive() {
		return sink != null;
	}

	/**
	 * Posts one event, swallowing anything the subscriber throws: a hook runs
	 * inside a packet handler or a frame and must never break the client.
	 */
	public static void post(Object event) {
		Consumer<Object> consumer = sink;
		if (consumer == null || event == null) {
			return;
		}
		try {
			consumer.accept(event);
		} catch (Throwable error) {
			System.err.println("[runelite] event dispatch failed: " + error);
		}
	}
}
