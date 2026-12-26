package com.jagex.game.runetek5.client.runelite;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Runs work on the game thread.
 *
 * <p>The ported shell schedules work through RuneLite's {@code ClientThread}.
 * The 592 client has no such service: everything runs on the single loop thread
 * started in {@code Class120_Sub1}, and that thread also owns the game state.
 * Handing work to it is therefore a queue drained at the frame boundary, not a
 * second executor.
 *
 * <p>Two properties matter and are tested:
 *
 * <ul>
 *   <li>order: tasks run in the order they were queued, once each;</li>
 *   <li>isolation: a task that throws is reported and the rest still run,
 *       because a plugin must never take the game loop down with it.</li>
 * </ul>
 *
 * <p>The thread is recorded on the first drain, so before the first frame no
 * thread claims to be the client thread. That is deliberate: a plugin that
 * asks at start-up gets "no" instead of a wrong thread.
 */
public final class ClientThreadBridge {

	private static final Deque<Runnable> QUEUE = new ArrayDeque<>();

	private static volatile Thread clientThread;

	private ClientThreadBridge() {
	}

	/** Records the calling thread as the game thread; called from the frame. */
	public static void markClientThread() {
		clientThread = Thread.currentThread();
	}

	/** True when the caller is the game thread. */
	public static boolean isClientThread() {
		Thread thread = clientThread;
		return thread != null && thread == Thread.currentThread();
	}

	/** Queues a task for the next frame. */
	public static void invokeLater(Runnable task) {
		if (task == null) {
			return;
		}
		synchronized (QUEUE) {
			QUEUE.add(task);
		}
	}

	/**
	 * Runs every queued task on the caller's thread.
	 *
	 * @return how many tasks ran, so a caller can tell whether the queue was
	 *         empty without draining twice
	 */
	public static int drain() {
		int executed = 0;
		while (true) {
			Runnable task;
			synchronized (QUEUE) {
				task = QUEUE.poll();
			}
			if (task == null) {
				return executed;
			}
			executed++;
			try {
				task.run();
			} catch (Throwable error) {
				System.err.println("[runelite] scheduled task failed: " + error);
				error.printStackTrace();
			}
		}
	}

	/** How many tasks are waiting; for tests and diagnostics. */
	public static int pending() {
		synchronized (QUEUE) {
			return QUEUE.size();
		}
	}

	static void resetForTest() {
		synchronized (QUEUE) {
			QUEUE.clear();
		}
		clientThread = null;
	}
}
