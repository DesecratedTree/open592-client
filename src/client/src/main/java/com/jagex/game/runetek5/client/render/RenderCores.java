package com.jagex.game.runetek5.client.render;
import com.jagex.game.runetek5.scene.render.Class70_Sub1;

import com.jagex.game.runetek5.config.material.texture.TextureType;

/**
 * How many worker threads the software rasteriser may use.
 *
 * <p>{@code TextureType.anInt4043} is both the number of workers the threaded
 * command queue creates ({@code Class70_Sub1.method5075}) and the flag that
 * makes {@code Class62} choose that queue over the single-threaded one. Stock
 * leaves it at 1, so the CPU renderer paints every tile and every plane on one
 * thread even though it is built for more; only the {@code mc2}..{@code mc4}
 * console commands ever raised it, and they forget it on exit.
 *
 * <p>The default stays at one worker because the workers share the rasteriser's
 * colour and depth buffers: two threads can draw overlapping triangles between
 * each other's depth tests, which shows up as flickering, z-fighting geometry.
 * The queue is correct for non-overlapping work, but the scene cannot guarantee
 * that, so more than one worker is an explicit, session-level experiment.
 *
 * <p>One worker uses the toolkit's existing buffers; each extra worker costs
 * its own {@code JavaThreadResource} scratch buffers.
 */
public final class RenderCores {

	/**
	 * One worker is the floor: the toolkit needs at least the main thread's
	 * resource, and 0 would divide the scene across nothing.
	 */
	public static final int MIN = 1;

	/**
	 * Four is the ceiling the queue can express: {@code Class70_Sub1.method5075}
	 * enqueues one bind byte per worker ({@code 0..n-1}) and the worker loop only
	 * recognises bytes {@code 0..3}, so a fifth worker would never be bound to a
	 * resource. It also matches the four scene planes the queue splits work by.
	 */
	public static final int MAX = 4;

	/** -1 until the first use resolves stock's one-worker default. */
	private static int cores = -1;

	private RenderCores() {
	}

	/** The count now in effect, resolving stock's default on first use. */
	public static int get() {
		if (cores < 0) {
			cores = defaultFor(Runtime.getRuntime().availableProcessors());
			TextureType.anInt4043 = cores;
		}
		return cores;
	}

	/**
	 * Sets and clamps the count for this session, and pushes it to the field the
	 * scene renderer reads. Nothing is remembered across restarts, matching how
	 * the stock console commands behaved.
	 *
	 * @return the count now in effect
	 */
	public static int set(int value) {
		cores = clamp(value);
		TextureType.anInt4043 = cores;
		return cores;
	}

	public static int clamp(int value) {
		if (value < MIN) {
			return MIN;
		}
		if (value > MAX) {
			return MAX;
		}
		return value;
	}

	/**
	 * Stock's default: one worker, whatever the machine has. More workers paint
	 * the same scene concurrently and can race the shared depth buffer, which is
	 * the safe-mode flicker; {@code mc2}..{@code mc4} can still call {@link #set}
	 * to opt in for the session.
	 */
	public static int defaultFor(int processors) {
		return MIN;
	}

	/** Test hook: forgets the resolved count, as a fresh process would. */
	static void resetForTest() {
		cores = -1;
	}
}
